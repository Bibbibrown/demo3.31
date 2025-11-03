package com.example.QuickStartConsumer;
//package com.example;

import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;


import com.reuters.rfa.common.Context;
import com.reuters.rfa.common.DispatchException;
import com.reuters.rfa.common.EventQueue;
import com.reuters.rfa.common.EventSource;
import com.reuters.rfa.common.Handle;
import com.reuters.rfa.dictionary.DictionaryException;
import com.reuters.rfa.omm.OMMEncoder;
import com.reuters.rfa.omm.OMMPool;
import com.reuters.rfa.session.Session;
import com.reuters.rfa.session.omm.OMMConsumer;
import com.example.utility.GenericOMMParser;
import com.reuters.rfa.config.ConfigDb;


// This is a main class to run QuickStartConsumer application.
// The purpose of this application is to demonstrate an RFA OMM Consumer
// connecting to OMM Provider, requesting data for items and receiving 
// responses. 
// After the initial request the application will periodically dispatch
// events from the event queue. The events contain response messages with
// requested data.
//
// This program accepts one command line parameter. This parameter is used 
// as a service name. For example if the name of the service is "DF_ONE", 
// and the application is started by a bat file, the command is shown below:
// QuickStartConsumer.bat DF_ONE
//
// The program creates an instance of this application and invokes the following steps:
// 1. Startup and initialization (method init())
// 2. Login (method login())
// 3. Item request (method itemReq()) This method is called when application received 
//    login response.
// 4. dispatch events (method run())
// 5. Shutdown and cleanup (method cleanup) This method is called when error is detected or
//    the run time expired.
//
// The application keeps the following members:
// Session _session - a session serving this application
// EventQueue _eventQueue - an event queue created by this application
//							to use for passing events from RFA to application
// OMMConsumer _consumer - an instance of event source representing this application
//							in the session
// LoginClient _loginClient - an instance of client class responsible for
//							handling the login messages
// ItemManager _itemManager - an instance of client class responsible for
//							handling the item messages
// OMMPool _pool - a memory pool, managed by RFA, allocated by application,
//							to use for application created message objects
// OMMEncoder _encoder - an instance of encoder allocated by the application
//							from the _pool. Application uses this encoder to
//							encode messages. An encoder does not have to be 
//							a member of the application, instead, can be used as 
//							a local variable. The recommended way is to have 
//							encoder as a member.
// String _serviceName - a string representing name of a service. It will be used to 
// 							request items. It is initially set to "DIRECT_FEED" but
//							can be modified by including command line parameter.

// 这是一个用于运行QuickStartConsumer应用程序的主类。
// 该应用程序的目的是演示一个RFA OMM消费者连接到OMM提供者，请求数据项并接收响应。
// 在初始请求后，应用程序会定期从事件队列中分派事件。事件包含响应消息和请求的数据。

public class QSConsumer
{

    //RFA objects
    protected Session              _session;// 会话对象
    protected EventQueue           _eventQueue; // 事件队列
    protected OMMConsumer          _consumer;// OMM消费者
    protected LoginClient          _loginClient; // 登录客户端
    protected ItemManager          _itemManager; // 项目管理器

    protected OMMEncoder           _encoder;// 消息编码器
    protected OMMPool              _pool; // 内存池
    protected String			   _serviceName = "ME";// 服务名称，默认值为"ME"

    protected String _ipAddress ;//声明 扩展工具


	// class constructor
    // 类构造方法
    public QSConsumer()
    {
        System.out.println("*****************************************************************************");
        System.out.println("*          Begin Quck Start Consumer Demo Program                           *");
        System.out.println("*****************************************************************************");
    }



    // This method is responsible for initialization
    // As shown in QuickStartGuide, the initialization includes the following steps:
    // 1. Initialize context
    // 2. Create event queue
    // 3. Initialize logger
    // 4. Acquire session
    // 5. Create event source
    // 6. Load dictionaries
    // It also instantiates application specific objects: memory pool, encoder.

    // 初始化方法，负责应用程序的初始化过程
    // 包括以下步骤：
    // 1. 初始化上下文
    // 2. 创建事件队列
    // 3. 初始化日志记录器
    // 4. 获取会话
    // 5. 创建事件源
    // 6. 加载字典
    // 还会实例化应用程序特定的对象：内存池、编码器
    public void init()
    {
    	// 1. Initialize context
        // 1. 初始化上下文
        Context.initialize();
        ConfigDb myDb = new ConfigDb();
        initializeConfigDb(myDb);
        Context.initialize(myDb);

        System.out.println(getServiceName());
        System.out.println(myDb.toString());
        String dbPara = myDb.toString();
        String[] lines = dbPara.split("\n");
        String line0 = lines[0];
        String[] ipAdd = line0.split(":");
        String ipAddress = ipAdd[1];
        System.out.println("IP是"+ipAddress+"字符是");
        //IP mailIP = new IP();
        //mailIP.setIpaddress(ipAddress);

        //_mySendMail.ipAddress = ipAddress;
        _ipAddress = ipAddress;






        // 2. Create an Event Queue
        // 2. 创建事件队列
        _eventQueue = EventQueue.create( "myEventQueue" );

        // 3. Initialize logger
        // The application utilizes logger from RFA. User sets the level 
        // to the desired value. The default is "Info".
        // 3. 初始化日志记录器
        Logger logger = Logger.getLogger("com.reuters.rfa");
        Level level = Level.INFO;// 设置日志级别
        logger.setLevel(level);
        Handler[] handlers = logger.getHandlers();

        // 如果没有设置Handler，使用控制台输出
        if(handlers.length == 0)
        {
        	Handler handler = new ConsoleHandler();
        	handler.setLevel(level);
        	logger.addHandler(handler);
        }

        // 设置所有Handler的日志级别
        for( int index = 0; index < handlers.length; index++ )
        {
        	handlers[index].setLevel(level);
        }

        // 4. Acquire a Session
        // 4. 获取会话


        //String connectionName = "myNamespace::conConnection";
        String sessionName = "myNamespace::myConnection";
        _session = Session.acquire( sessionName);
        //_session = Session.acquire( connectionName);

        if ( _session != null )
        {
            System.out.println("Session的名称是。。。。"+_session.getName());
            System.out.println("Session的String是。。。。"+_session.toString());
        }
        if ( _session == null )
        {
            System.out.println( "Could not acquire session.无法获取会话" );
            Context.uninitialize();
            System.exit(1);
        }



        // 5. Create an OMMConsumer event source
        // 5. 创建OMMConsumer事件源
        _consumer = (OMMConsumer) _session.createEventSource(EventSource.OMM_CONSUMER, "myOMMConsumer", true);
        

        // 6. Load dictionaries
    	// Application may choose to down-load the enumtype.def and RWFFldDictionary
    	// This example program loads the dictionaries from files.
        // 6. 加载字典
        // 加载RFA字典文件，应用程序可以选择从文件加载字典
    	String fieldDictionaryFilename = "./etc/RDM/RDMFieldDictionary";
    	String enumDictionaryFilename = "./etc/RDM/enumtype.def";
    	try
    	{
    		GenericOMMParser.initializeDictionary(fieldDictionaryFilename, enumDictionaryFilename);
    	}
    	catch (DictionaryException ex)
    	{
    		System.out.println("ERROR: Unable to initialize dictionaries 无法初始化字典");
    		System.out.println(ex.getMessage());
    		if(ex.getCause() != null)
    			System.err.println(": " + ex.getCause().getMessage());
    		cleanup();// 发生错误时清理资源
    		return;
    	}

        //Create a OMMPool.
        // 创建OMMPool
        _pool = OMMPool.create();

        //Create an OMMEncoder
        // 创建OMMEncoder
        _encoder = _pool.acquireEncoder();
    }

    public void initializeConfigDb(ConfigDb configDb) {

        configDb.addVariable("myNamespace.Sessions.myConnection.connectionList","myConnetion");
        configDb.addVariable("myNamespace.Connections.myConnetion.connectionType","RSSL");
        configDb.addVariable("myNamespace.Connections.myConnetion.serverList","8.141.94.37");
        configDb.addVariable("myNamespace.Connections.myConnetion.portNumber","14002");

//         configDb.addVariable("myNS.Sessions.mySeen.connectionList","myCon1");
//        configDb.addVariable("myNS.Connections.myCon1.connectionType","RSSL");
//        configDb.addVariable("myNS.Connections.myCon1.serverList","117.50.172.220");
//        configDb.addVariable("myNS.Connections.myCon1.portNumber","14002");

//        configDb.addVariable("myNS.Sessions.mySeen.connectionList","myCon2");
//        configDb.addVariable("myNS.Connections.myCon2.connectionType","RSSL");
//        configDb.addVariable("myNS.Connections.myCon2.serverList","117.50.195.227");
//        configDb.addVariable("myNS.Connections.myCon2.portNumber","14002");

//        configDb.addVariable("myNS.Sessions.mySeen.connectionList","myCon2");
//        configDb.addVariable("myNS.Connections.myCon2.connectionType","RSSL");
//        configDb.addVariable("myNS.Connections.myCon2.serverList","117.50.184.228");
//        configDb.addVariable("myNS.Connections.myCon2.portNumber","14002");

    }

    public class IP {
        private String ipaddress;
        public String getIpaddress(){
            return ipaddress;
        }

        public void setIpaddress(String s){
            this.ipaddress = ipaddress;
        }
    }

//    public void getIPaddress()
//    {
//        System.out.println("打印IP地址");
//    }

    // This method utilizes the LoginClient class to send login request
    // 使用LoginClient类发送登录请求
    public void login()
    {
        //Initialize client for login domain.
        // 初始化登录客户端
        _loginClient = new LoginClient(this);

    	//Send login request
        // 发送登录请求
    	_loginClient.sendRequest();
    }

    // This method is called by _loginClient upon receiving successful login response
    // // 登录成功后调用该方法，开始发送数据项请求.
    public void processLogin()
    {
            System.out.println("QSConsumerDemo"+" Login successful");
            // The application successfully logged in 
            // Now we can send the item(s) request
        // 登录成功后，发送项目请求
            itemRequests();
    }

    // This method is called when the login was not successful
    // The application exits
    // 登录失败时调用此方法，应用程序退出
    public void loginFailure()
    {
    	System.out.println("OMMConsumerDemo"+": Login has been denied / rejected / closed 登录被拒绝或关闭");
    	System.out.println("OMMConsumerDemo"+": Preparing to clean up and exiting 正在准备清理并退出");
    	_loginClient = null;
    	cleanup();
    }

    // This method utilizes ItemManager class to request items
    // 使用ItemManager类请求数据项
	void itemRequests()
	{
        //Initialize item manager for item domains
        // 初始化项目管理器
        _itemManager = new ItemManager(this);

        // Send requests
        // 发送请求
        _itemManager.sendRequest();
	}
	
	// This method dispatches events
    // 该方法用于分派事件
    public void run()
    {
    	// The run time is set arbitrary to 120 seconds
        // 设定运行时间为120秒
    	//int runTime = 1200;
        // save start time to measure run time
        //long startTime = System.currentTimeMillis();  // 获取开始时间
        while(true)
        //while( ( System.currentTimeMillis() - startTime ) < runTime * 1000  )
        try
        {
            _eventQueue.dispatch( 1000 ); // 每秒派发一次事件
        }
        catch (DispatchException de )
        {

            System.out.println("EventQueue has been deactivated 事件队列已被停用");
            return;
        }
        //System.out.println( runTime + " seconds elapsed 秒已过, " + getClass().toString() + " cleaning up 正在清理资源");
    }

    // This method cleans up resources when the application exits
    // As shown in QuickStartGuide, the shutdown and cleanup includes the following steps:
    // 1. Deactivate event queue
    // 2. Unregister item interest
    // 3. Unregister login
    // 4. Destroy event queue
    // 5. Destroy event source
    // 6. Release session
    // 7. Uninitialize context

    // 应用程序退出时清理资源
    // 包括以下步骤：
    // 1. 停用事件队列
    // 2. 取消订阅数据项
    // 3. 取消登录
    // 4. 销毁事件队列
    // 5. 销毁事件源
    // 6. 释放会话
    // 7. 反初始化上下文
	public void cleanup()
    {
        System.out.println(Context.string());

        // 1. Deactivate event queue
        // 1. 停用事件队列
        _eventQueue.deactivate();

        // 2. Unregister item interest
        // 2. 取消订阅数据项
        if (_itemManager != null)
        	_itemManager.closeRequest();

        // 3. Unregister login
        // 3. 取消登录
    	if (_loginClient != null)
    		_loginClient.closeRequest();
    	
    	// 4. Destroy event queue
        // 4. 销毁事件队列
    	_eventQueue.destroy();
    	
    	// 5. Destroy event source
        // 5. 销毁事件源
    	if (_consumer != null)
			_consumer.destroy();

    	// 6. Release session
        // 6. 释放会话
        _session.release();

        // 7. Uninitialize context
        // 7. 反初始化上下文
        Context.uninitialize();

        System.out.println(getClass().toString() + " exiting 退出");
		System.exit(0);
    }


    public EventQueue getEventQueue()
    {
        return _eventQueue;
    }

    public OMMConsumer getOMMConsumer()
    {
        return _consumer;
    }

    public OMMEncoder getEncoder()
    {
        return _encoder;
    }

    public OMMPool getPool()
    {
        return _pool;
    }



    public Handle getLoginHandle()
    {
    	if ( _loginClient != null )
    	{
    		return _loginClient.getHandle();
    	}
    	
    	return null;
    }
    
    protected String getServiceName()
    {
    	return _serviceName;
    }

    // This is a main method of the QuickStartConsumer application.
    // A serviceName is hard coded to "DIRECT_FEED" but can be overridden by a string 
    // passed to the demo as a command line parameter.
    // Refer to QuickStartGuide for the RFA OMM Consumer application life cycle.
    // The steps shown in the guide are as follows:
    // Startup and initialization
    // Login
    // Item requests
    // Dispatch events
    // Shutdown and cleanup
    public static void main( String argv[] )
    {
    	// Create a demo instance
        QSConsumer demo = new QSConsumer();

        // If the user is connecting to the Enterprise Platform, the serviceName
        // should be set to the service name that is offered by the provider.
        // The name is passed as a command line parameter.
    	if ((argv != null) && (argv.length > 0))
    	{
    		demo._serviceName = argv[0];
    	}

    	// Startup and initialization
        demo.init();

        // Login
        // and Item request
        // Item requests is done after application received login response.
        // The method itemRequests is called from processLogin method.
        demo.login();

        //Dispatch events
        demo.run();

        // Shutdown and cleanup
        demo.cleanup();
    }
}
