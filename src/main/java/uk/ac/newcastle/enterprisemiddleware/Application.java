package uk.ac.newcastle.enterprisemiddleware;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;
import org.h2.tools.Server;
import java.sql.SQLException;

/** H2 TCP server used by the university tutorial for local DBeaver inspection.
 * For Part 3 cloud deployment, follow the coursework warning: remove this H2
 * server startup and switch the datasource URL to the cloud-safe in-memory URL.
 */
@QuarkusMain
public class Application {
    private static Server server;
    public static void main(String[] args) {
        try {
            server = Server.createTcpServer("-tcpPort", "9092", "-tcpAllowOthers", "-ifNotExists").start();
        } catch (SQLException e) {
            throw new RuntimeException("Could not start H2 server", e);
        }
        Quarkus.run(args);
    }
}
