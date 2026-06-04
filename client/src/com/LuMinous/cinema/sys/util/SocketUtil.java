package com.LuMinous.cinema.sys.util;

import com.LuMinous.cinema.sys.message.Message;

import java.io.*;
import java.net.Socket;

/**
 * 套接字工具类
 */
public class SocketUtil {

    private static final String IP = "26.76.219.40";

    private static final int PORT = 8888;

    /**
     * 向服务器端发送消息
     * @param msg   消息
     * @return
     * @param <T>   不确定发送消息携带的数据类型，因此使用泛型
     * @param <V>   不确定接受的数据类型，因此使用泛型
     */
    public static <T,V> V sendMessage(Message<T> msg){
        try {
            Socket client = new Socket(IP,PORT);
            //获取输出流
            OutputStream out = client.getOutputStream();
            //将输出流包装为对象输出流
            ObjectOutputStream oos = new ObjectOutputStream(out);
            //对象流写对象（信息传输）
            oos.writeObject(msg);
            //强制将对象流中的信息刷出
            oos.flush();
            //信息传输完毕
            client.shutdownOutput();
            //获取输入流
            InputStream is = client.getInputStream();
            //将输入流包装为对象输入流
            ObjectInputStream ois = new ObjectInputStream(is);

            V result = (V) ois.readObject();
            //信息读取完毕
            client.shutdownInput();
            return result;
        } catch (Exception e) {
            return null;
        }
    }


}
