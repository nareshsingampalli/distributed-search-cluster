

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.apache.zookeeper.KeeperException;

import cluster.management.OnElectionCallback;
import cluster.management.ServiceRegistry;
import networking.WebServer;
import networking.WebClient;
import search.SearchCoordinator;
import search.SearchWorker;

public class OnElectionAction implements OnElectionCallback {
	
	private final ServiceRegistry workersServiceRegistry ;
	private final ServiceRegistry coordinatorsServiceRegistry ;
	private final int port;
	private WebServer webserver;
	public OnElectionAction(ServiceRegistry workersServiceRegistry, ServiceRegistry coordinatorsServiceRegistry,int port) {
		this.workersServiceRegistry=workersServiceRegistry;
		this.coordinatorsServiceRegistry = coordinatorsServiceRegistry;
		this.port = port;
	}
	
		
	@Override
	public void onElectedToBeLeader() {
		// TODO Auto-generated method stub

		workersServiceRegistry.unregisterFromCluster();
		workersServiceRegistry.registerForUpdates();
		if(webserver != null) {
			webserver.stop();
		}
	
			SearchCoordinator searchCoordinator = new SearchCoordinator(workersServiceRegistry,new WebClient());
			webserver = new WebServer(port, searchCoordinator);
			webserver.startServer();
			try {
				String currentServerAddress = String.format("http://%s:%d%s", InetAddress.getLocalHost().getHostAddress(),port,searchCoordinator.getEndpoint());
				coordinatorsServiceRegistry.registerToCluster(currentServerAddress);
			}catch(Exception e) {
				return;	 
			}
	}

	@Override
	public void onWorker() {
		SearchWorker searchWorker = new SearchWorker();
		webserver = new WebServer(port, searchWorker);
		webserver.startServer();
		try {
			String currentServerAddress = 
					String.format("http://%s:%d%s", InetAddress.getLocalHost().getHostAddress(),port,searchWorker.getEndpoint());
			workersServiceRegistry.registerToCluster(currentServerAddress);
		} catch (UnknownHostException e) {
			// TODO Auto-generated catch block
			
		} catch (KeeperException e) {
			// TODO Auto-generated catch block
			
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			
		}

	}

}
