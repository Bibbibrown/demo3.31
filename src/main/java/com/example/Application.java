package com.example;

import com.example.QuickStartConsumer.QSConsumer;

public class Application {

    public static void main(String[] args) {

        //System.out.println("hello world");

        //MySendMail sendMail = new MySendMail();
        //sendMail.sendMail("hello aa");

        // Create a demo instance
        QSConsumer demo = new QSConsumer();
        //QSConsumer demo2 = new QSConsumer();

        // If the user is connecting to the Enterprise Platform, the serviceName
        // should be set to the service name that is offered by the provider.
        // The name is passed as a command line parameter.
        //if ((argv != null) && (argv.length > 0))
        //{
        //	demo._serviceName = argv[0];
        //}

        // Startup and initialization
        demo.init();
        //demo2.init();

        // Login
        // and Item request
        // Item requests is done after application received login response.
        // The method itemRequests is called from processLogin method.
        demo.login();
        //demo2.login();

        //Dispatch events
        demo.run();
        //demo2.run();

        // Shutdown and cleanup
        demo.cleanup();
        //demo2.cleanup();
    }


}
