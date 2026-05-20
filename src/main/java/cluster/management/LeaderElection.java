package cluster.management;

import java.util.Collections;
import java.util.List;

import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooDefs;
import org.apache.zookeeper.ZooKeeper;
import org.apache.zookeeper.data.Stat;

public class LeaderElection implements Watcher {
	private static final String ELECTION_NAMESPACE = "/election";
	private static String currentZnodeName;
	private final ZooKeeper zooKeeper;
	private final OnElectionCallback onElectionCallback;
	public LeaderElection(ZooKeeper zooKeeper, OnElectionCallback onElectionCallback) {
		this.zooKeeper=zooKeeper;
		this.onElectionCallback = onElectionCallback;	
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
				onElectionCallback.onElectedToBeLeader();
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
		onElectionCallback.onWorker();
		System.out.println("Watching znode "+predecessorZnodeName);
		System.out.println();
	}
	@Override
	public void process(WatchedEvent event) {
		switch(event.getType()) {
		case NodeDeleted:
			try {
				reelectLeader();
			} catch (KeeperException | InterruptedException e) {
				// TODO Auto-generated catch block
				
			}
		}
		
	}
	
}
