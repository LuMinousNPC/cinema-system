package com.LuMinous.cinema.sys.starter;

import com.LuMinous.cinema.sys.entity.User;
import com.LuMinous.cinema.sys.ui.LoginFrame;

import javax.swing.*;

/**
 * 影院客户端主入口类
 * 已从命令行交互重构为 Swing 图形界面
 */
public class CinemaClient {

    // 当前登录用户（静态共享）
    private static User currentUser;

    /**
     * 获取当前登录用户
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * 设置当前登录用户（登录成功后调用）
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * 程序入口方法
     * 设置系统外观风格并启动登录界面
     */
    public static void main(String[] args) {
        try {
            // 设置为系统原生外观风格
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        // 在事件调度线程中启动登录界面
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}