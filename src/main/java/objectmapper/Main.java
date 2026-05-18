package objectmapper;

import org.apache.catalina.startup.Tomcat;

public class Main {

    public static void main(String[] args) throws Exception {

        Tomcat tomcat = new Tomcat();

        tomcat.setPort(8080);

        tomcat.getConnector();

        tomcat.addWebapp(
                "",
                System.getProperty("java.io.tmpdir")
        );

        tomcat.start();

        System.out.println("Server started on port 8080");

        tomcat.getServer().await();
    }
}