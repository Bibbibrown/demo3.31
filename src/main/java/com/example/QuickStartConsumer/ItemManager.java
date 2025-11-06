package com.example.QuickStartConsumer;

import com.example.utility.GenericOMMParser;
import com.reuters.rfa.common.Client;
import com.reuters.rfa.common.Event;
import com.reuters.rfa.common.Handle;
import com.reuters.rfa.omm.OMMMsg;
import com.reuters.rfa.omm.OMMPool;
import com.reuters.rfa.rdm.RDMInstrument;
import com.reuters.rfa.rdm.RDMMsgTypes;
import com.reuters.rfa.session.omm.OMMItemEvent;
import com.reuters.rfa.session.omm.OMMItemIntSpec;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

// This class is a Client implementation that is utilized to handle item requests
// and responses between application and RFA.
// An instance of this class is created by QSConsumerDemo.
// This class performs the following functions:
// - Creates and encodes item request messages and registers the client (itself) 
// - with RFA (method sendRequest()). The registration will cause RFA
//  to send item open request. RFA will return back a handle instance.
// This application will request two items - TRI.N and MSFT.O.
// - Unregisters the client in RFA (method closeRequest()).
// - Processes events for this client (method processEvent()). processEvent() method
// must be implemented by a class that implements Client interface.
//
// The class keeps the following members:
// ArrayList<Handle> _itemHandles - handles returned by RFA on registering the items
//							application uses this handles to identify the items
// QSConsumerDemo _mainApp - main application class

// 该类实现了Client接口，用于处理应用程序和RFA之间的项目请求和响应。
// QSConsumerDemo类创建此类的实例。
// 该类执行以下功能：
// - 创建并编码项目请求消息，并将客户端（即本身）注册到RFA（方法：sendRequest()）。注册将导致RFA发送项目打开请求，RFA将返回一个句柄实例。
//   本应用程序将请求两个项目 - TRI.N 和 MSFT.O。
// - 注销客户端（方法：closeRequest()）
// - 处理该客户端的事件（方法：processEvent()）。processEvent()方法必须由实现Client接口的类实现。
//
// 该类包含以下成员变量：
// ArrayList<Handle> _itemHandles - RFA返回的注册项目的句柄，应用程序使用这些句柄来标识项目。
// QSConsumer _mainApp - 主应用程序类
public class ItemManager implements Client
{
    // 存储RFA返回的项目句柄
    ArrayList<Handle> _itemHandles;
    // 引用主应用程序类
    QSConsumer _mainApp;

    private	String	_className = "ItemManager";// 类名

    private HashMap<Handle, String> _handleToItemName; // 新增：句柄到项目名称的映射

    // constructor
    public ItemManager(QSConsumer mainApp)
    {
        _mainApp = mainApp;// 设置主应用程序引用
        _itemHandles = new ArrayList<Handle>();// 初始化句柄列表

        //2025-11-04
        //@@初始化映射
        _handleToItemName = new HashMap<Handle, String>();
    }

    // creates streaming request messages for items and register them to RFA
    // 创建项目请求消息并注册到RFA
    public void sendRequest()
    {
        System.out.println(_className+".sendRequest: Sending item requests");
        String serviceName = _mainApp._serviceName; // 获取服务名称
        String [] itemNames = {"XAU,XAG=,EUR="};// 项目名称列表，这里以黄金的国际标识符为例
        short msgModelType = RDMMsgTypes.MARKET_PRICE;// 消息模型类型，表示市场价格

        OMMItemIntSpec ommItemIntSpec = new OMMItemIntSpec();// 创建OMM项目规范实例

        //Preparing item request message
        // 准备项目请求消息
        OMMPool pool = _mainApp.getPool();// 获取OMM消息池
        OMMMsg ommmsg = pool.acquireMsg();// 从池中获取消息

        ommmsg.setMsgType(OMMMsg.MsgType.REQUEST); // 设置消息类型为请求
        ommmsg.setMsgModelType(msgModelType);// 设置消息模型类型
        ommmsg.setIndicationFlags(OMMMsg.Indication.REFRESH);// 设置标识为刷新
        ommmsg.setPriority((byte) 1, 1);// 设置优先级
        
        // Setting OMMMsg with negotiated version info from login handle
        // 设置OMM消息的登录关联元数据
        if( _mainApp.getLoginHandle() != null )
        {
        	ommmsg.setAssociatedMetaInfo(_mainApp.getLoginHandle());// 将登录句柄关联到消息
        }

        // register for each item
        // 为每个项目注册请求
        for (int i = 0; i < itemNames.length; i++)
        {
        	String itemName = itemNames[i];
            System.out.println(_className+": Subscribing to " + itemName);

        	ommmsg.setAttribInfo(serviceName, itemName, RDMInstrument.NameType.RIC); // 设置项目的属性信息

        	//Set the message into interest spec
            // 将消息设置到兴趣规范中
            ommItemIntSpec.setMsg(ommmsg);
            Handle  itemHandle = _mainApp.getOMMConsumer().registerClient(
            		_mainApp.getEventQueue(), ommItemIntSpec, this, null);// 注册客户端并返回句柄
            _itemHandles.add(itemHandle);// 将句柄添加到句柄列表

            //2025-11-04
            //@@保存映射关系
            _handleToItemName.put(itemHandle, itemName);
        }
        pool.releaseMsg(ommmsg); // 释放消息池中的消息
    }

    // Unregisters/unsubscribes login handle
    // 注销/取消订阅项目
    public void closeRequest()
    {
        // 取消注册所有项目句柄
    	while (!_itemHandles.isEmpty())
    	{
    		Handle itemHandle = _itemHandles.remove(0);// 获取并移除第一个句柄
            _mainApp.getOMMConsumer().unregisterClient(itemHandle);// 注销客户端
        }
        _itemHandles.clear();// 清空句柄列表
    }

    // This is a Client method. When an event for this client is dispatched,
    // this method gets called.
    // 客户端方法。当事件被派发时，此方法被调用
    public void processEvent(Event event)
    {
        System.out.println("==ItemManager Print==  当前时间:"+new Date()+" ----------------------->项目消息");
    	// Completion event indicates that the stream was closed by RFA
        // 如果事件类型是完成事件，表示RFA已关闭流
    	if (event.getType() == Event.COMPLETION_EVENT)
    	{
    		System.out.println(_className+": Receive a COMPLETION_EVENT, "+ event.getHandle());
    		return;// 退出方法
    	}

    	// check for an event type; it should be item event.
        // 检查事件类型是否为项事件
        System.out.println(_className+"...processEvent: 收到Item事件");
        System.out.println(new Date());
        if (event.getType() != Event.OMM_ITEM_EVENT) 
        {
            System.out.println("错误: "+_className+" 收到不支持的事件类型.");
            //_mainApp.cleanup();
            return; // 如果事件类型不正确，则退出方法
        }

        OMMItemEvent ie = (OMMItemEvent) event;
        OMMMsg respMsg = ie.getMsg();

        //@@通过句柄获取对应的项目名称
        //2025-11-04
        Handle handle = event.getHandle();
        String itemName = _handleToItemName.get(handle);
        System.out.println("收到数据 for: " + itemName + " (Handle: " + handle + ")");

        try {
            // parseIp 方法是 void 返回类型，直接调用即可
            GenericOMMParser.parseWithName(respMsg, _mainApp._ipAddress,itemName);
        } catch (Exception e) {
            System.out.println("处理消息时发生错误: " + e.getMessage());
        }
    }
}
