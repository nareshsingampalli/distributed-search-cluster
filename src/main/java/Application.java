
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooDefs;
import org.apache.zookeeper.ZooKeeper;
import org.apache.zookeeper.data.Stat;

import cluster.management.LeaderElection;
import cluster.management.ServiceRegistry;

public class Application implements Watcher {
	private static final String ZOOKEEPER_ADDRESS = "localhost:2181";
	private static final int SESSION_TIMEOUT  = 3000;
	private static final String ELECTION_NAMESPACE = "/election";
	private static final String TARGET_NODE = "/target_znode";
	private static final int DEFAULT_PORT = 8080;
	private ZooKeeper zooKeeper;
	private String currentZnodeName;
	public static void main(String[] args) throws IOException, InterruptedException, KeeperException {
		// TODO Auto-generated method stub
		int currentServerPort = args.length == 1 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
		Application application = new Application();
		ZooKeeper zooKeeper = application.connectToZookeeper();
//		ServiceRegistry serviceRegistry = new ServiceRegistry(zooKeeper);
		
		ServiceRegistry wokerServiceRegistry = new ServiceRegistry(zooKeeper,ServiceRegistry.WORKERS_REGISTRY_ZNODE);

		ServiceRegistry coordinatorsServiceRegistry = new ServiceRegistry(zooKeeper,ServiceRegistry.COORDINATORS_REGISTRY_ZNODE);
		
		OnElectionAction onElectionAction = new OnElectionAction(wokerServiceRegistry,coordinatorsServiceRegistry, currentServerPort);
		LeaderElection leaderElection = new LeaderElection(zooKeeper,onElectionAction);

		leaderElection.volunteerForLeadership();
//		leaderElection.electLeader();
		leaderElection.reelectLeader();
		application.run();
		application.close();
		System.out.println("Exiting from zookeeper");
	}
	public void volunteerForLeadership() throws KeeperException, InterruptedException {
		String znodePrefix = ELECTION_NAMESPACE + "/c_";
		String zondeFullPath = zooKeeper.create(znodePrefix, new byte[] {}, ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);
		System.out.println("znode name"+ zondeFullPath);
		this.currentZnodeName = zondeFullPath.replace(ELECTION_NAMESPACE+"/", "");
	}
	
	public void reelectLeader() throws KeeperException, InterruptedException {
		Stat predecessorStat = null;
		String predecessorZnodeName = "";
		while(predecessorStat == null) {
			List<String> znodesList = zooKeeper.getChildren(ELECTION_NAMESPACE, false);
			Collections.sort(znodesList);
			String smallestChild = znodesList.get(0);
			
			if(smallestChild.equals(currentZnodeName)) {
				System.out.println("I'm the leader");
				return;
			}
			else {
				System.out.println("I'm not the leader");
				int predecessorIdx = Collections.binarySearch(znodesList, currentZnodeName)-1;
				System.out.println("predecessorIdx "+predecessorIdx);
				predecessorZnodeName = znodesList.get(predecessorIdx);
				predecessorStat = zooKeeper.exists(ELECTION_NAMESPACE+ "/" + predecessorZnodeName, this);
			}
		}
		
		System.out.println("Watching znode "+predecessorZnodeName);
		System.out.println();
	}
	
	public ZooKeeper connectToZookeeper() throws IOException {
		this.zooKeeper = new ZooKeeper(ZOOKEEPER_ADDRESS, SESSION_TIMEOUT,this);
		return zooKeeper;
	}
	
	public void run() throws InterruptedException{
		synchronized(zooKeeper) {
			zooKeeper.wait();
		}
	}
	
	public void close() throws InterruptedException {
		zooKeeper.close();
	}
	
	public void watchTargetZnode() throws KeeperException, InterruptedException {
		Stat stat  = zooKeeper.exists(TARGET_NODE, this);
		if(stat == null) {
			return;
		}
		byte[] data  = zooKeeper.getData(TARGET_NODE, this, stat);
		List<String>  znodesList = zooKeeper.getChildren(ELECTION_NAMESPACE, this);
		
		System.out.println("Data "+new String(data)+ " children: "+znodesList);
	}
	
	@Override
	public void process(WatchedEvent event) {
		switch(event.getType()) {
		case None:
			if(event.getState() == Event.KeeperState.SyncConnected) {
				System.out.println("Successfully connected to ZooKeeper");
			}else {
				System.out.println("Disconnected to ZooKeeper event");
				synchronized(zooKeeper) {
					zooKeeper.notifyAll();
				}
			}
			break;
//		case NodeCreated:
//			System.out.println(TARGET_NODE + " was created");
//			break;
//		case NodeDataChanged:
//			System.out.println(TARGET_NODE + "data changed");
//			break;
//		case NodeChildrenChanged:
//			System.out.println(TARGET_NODE + " children changed");
//			break;
		}
//	try {
//		watchTargetZnode();
//	} catch (KeeperException | InterruptedException e) {
//		// TODO Auto-generated catch block
//		
//	}
	}

}
