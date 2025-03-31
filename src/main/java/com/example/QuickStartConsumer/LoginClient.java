package com.example.QuickStartConsumer;

import com.reuters.rfa.common.Client;
import com.reuters.rfa.common.Event;
import com.reuters.rfa.common.Handle;
import com.reuters.rfa.omm.*;
import com.reuters.rfa.rdm.RDMMsgTypes;
import com.reuters.rfa.rdm.RDMUser;
import com.reuters.rfa.session.omm.OMMItemEvent;
import com.reuters.rfa.session.omm.OMMItemIntSpec;
import com.example.utility.GenericOMMParser;

import java.net.InetAddress;
import java.util.Date;

// This class is a Client implementation that is utilized to handle login activities
// between application and RFA.
// An instance of this class is created by QSConsumerDemo.
// This class performs the following functions:
// - Creates and encodes login request message (method encodeLoginReqMsg()).
// - Registers the client (itself) with RFA (method sendRequest()). The registration
// will cause RFA to send login request. RFA will return back a handle instance.
// - Unregisters the client in RFA (method closeRequest()).
// - Processes events for this client (method processEvent()). processEvent() method
// must be implemented by a class that implements Client interface.
//
// The class keeps the following members:
// Handle 	_loginHandle - a handle returned by RFA on registering the client
//							application uses this handle to identify this client
// QSConsumerDemo _mainApp - main application class

// 该类实现了Client接口，用于处理应用程序与RFA之间的登录请求和响应。
// 此类由QSConsumerDemo创建。
// 该类执行以下功能：
// - 创建并编码登录请求消息（方法：encodeLoginReqMsg()）
// - 注册客户端（即本身）到RFA（方法：sendRequest()）。注册会导致RFA发送登录请求，RFA会返回一个句柄实例。
// - 注销客户端（方法：closeRequest()）
// - 处理客户端的事件（方法：processEvent()）。processEvent()方法必须由实现Client接口的类来实现。
//
// 该类包含以下成员：
// Handle _loginHandle - RFA返回的句柄，用于标识客户端
// QSConsumer _mainApp - 主应用程序类
public class LoginClient implements Client
{
    Handle _loginHandle; // 登录请求的句柄
    QSConsumer _mainApp;// 引用主应用程序类

	private String _className = "LoginClient";// 类名

	// constructor
    // 构造方法
	public LoginClient(QSConsumer mainApp)
    {
        _mainApp = mainApp;// 设置主应用程序引用
    }

    // Gets encoded streaming request messages for Login and register it to RFA
    // 创建并发送登录请求消息，并注册客户端到RFA
    public void sendRequest()
    {
        OMMMsg ommmsg = encodeLoginReqMsg();// 编码登录请求消息
        OMMItemIntSpec ommItemIntSpec = new OMMItemIntSpec(); // 创建OMM项规格实例
        ommItemIntSpec.setMsg(ommmsg); // 设置消息
        System.out.println(_className+": 发送登录请求");
        _loginHandle = _mainApp.getOMMConsumer().registerClient(
                        _mainApp.getEventQueue(), ommItemIntSpec, this, null);
    }

    // Encodes request message for login
    // 注册客户端并获取句柄
    private OMMMsg encodeLoginReqMsg()
    {
        String username = "Xtra_123";// 默认用户名为"guest"
    //    try { username = System.getProperty("user.name"); }  catch( Exception e ) {} // 获取系统用户名
        String application = "333"; // 应用程序ID
        String position = "1.1.1.1/net";// 默认位置
        try { position = InetAddress.getLocalHost().getHostAddress() + "/" +
              InetAddress.getLocalHost().getHostName(); }  catch( Exception e ) {}

        OMMEncoder encoder = _mainApp.getEncoder();// 获取OMM编码器
        OMMPool pool = _mainApp.getPool();// 获取OMM消息池
        encoder.initialize(OMMTypes.MSG, 500); // 初始化编码器
        OMMMsg msg = pool.acquireMsg();// 获取消息
        // 设置消息的各项属性
        msg.setMsgType(OMMMsg.MsgType.REQUEST);// 设置消息类型为请求
        msg.setMsgModelType(RDMMsgTypes.LOGIN); // 设置消息模型类型为登录
        msg.setIndicationFlags(OMMMsg.Indication.REFRESH);// 设置标识为刷新
        msg.setAttribInfo(null, username, RDMUser.NameType.USER_NAME);// 设置用户名属性
        System.out.println(username);

        // 编码消息
        encoder.encodeMsgInit(msg, OMMTypes.ELEMENT_LIST, OMMTypes.NO_DATA);
        encoder.encodeElementListInit(OMMElementList.HAS_STANDARD_DATA, (short)0, (short) 0);
        encoder.encodeElementEntryInit(RDMUser.Attrib.ApplicationId, OMMTypes.ASCII_STRING);
        encoder.encodeString(application, OMMTypes.ASCII_STRING);// 编码应用程序ID
        encoder.encodeElementEntryInit(RDMUser.Attrib.Position, OMMTypes.ASCII_STRING);
        encoder.encodeString(position, OMMTypes.ASCII_STRING); // 编码位置
        encoder.encodeElementEntryInit(RDMUser.Attrib.Role, OMMTypes.UINT);
	    encoder.encodeUInt((long)RDMUser.Role.CONSUMER);// 设置角色为消费者

        
        encoder.encodeAggregateComplete();// 完成编码

        //Get the encoded message from the encoder
        // 获取编码后的消息
        OMMMsg encMsg = (OMMMsg)encoder.getEncodedObject();

        //Release the message that own by the application
        // 释放池中的原始消息
        pool.releaseMsg(msg);

        return encMsg; //return the encoded message // 返回编码后的消息
    }

    // Unregisters/unsubscribes login handle
    // 注销客户端
    public void closeRequest()
    {
    	if (_loginHandle != null)
    	{
	        _mainApp.getOMMConsumer().unregisterClient(_loginHandle); // 注销客户端
	        _loginHandle = null;// 清空句柄
    	}
    }

    // This is a Client method. When an event for this client is dispatched,
    // this method gets called.
    // 该方法会在事件被分派时调用
    public void processEvent(Event event)
    {
        System.out.println("当前时间:"+new Date()+" ------------------------------->登录消息");
    	// Completion event indicates that the stream was closed by RFA
        // 完成事件表示RFA关闭了数据流
    	if (event.getType() == Event.COMPLETION_EVENT)
    	{
    		System.out.println(_className+":  收到 COMPLETION_EVENT, "+ event.getHandle());
    		return;
    	}


        OMMItemEvent ie = (OMMItemEvent) event;// 将事件转换为OMM项事件
        OMMMsg respMsg = ie.getMsg();// 获取响应消息

        // The login is unsuccessful, RFA forwards the message from the network
        // 如果响应消息为最终状态，表示登录失败
        if (respMsg.isFinal())
        {
        	System.out.println(_className+": Login Response message is final.登录响应消息是最终的");
        	GenericOMMParser.parse(respMsg);// 解析消息
        	_mainApp.loginFailure(); // 调用登录失败处理方法
        	return;
        }

        // The login is successful, RFA forwards the message from the network
        // 如果登录成功，RFA返回登录状态消息
        if ((respMsg.getMsgType() == OMMMsg.MsgType.STATUS_RESP) &&
                (respMsg.has(OMMMsg.HAS_STATE)) &&
                (respMsg.getState().getStreamState() == OMMState.Stream.OPEN) &&
                (respMsg.getState().getDataState() == OMMState.Data.OK) )
        {
            System.out.println(_className+": Received Login STATUS OK Response 收到登录状态正常的响应");
            //第一步  获取到正确的数据 后得解析
            //GenericOMMParser.parse(respMsg);// 解析消息
            GenericOMMParser.parseIp(respMsg,_mainApp._ipAddress);
            _mainApp.processLogin();// 处理登录成功
        }
        else // This message is sent by RFA indicating that RFA is processing the login // 如果RFA正在处理登录请求，返回的是正在处理中消息
        {
            System.out.println (_className+": Received Login Response 收到登录响应，还没有登录成功 - "+ OMMMsg.MsgType.toString(respMsg.getMsgType()));
            //GenericOMMParser.parse(respMsg);
            GenericOMMParser.parseIp(respMsg,_mainApp._ipAddress);
        }
    }

    // 获取登录请求的句柄
    public Handle getHandle()
    {
    	return _loginHandle;
    }
}
