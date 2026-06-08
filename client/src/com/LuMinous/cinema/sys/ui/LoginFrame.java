package com.LuMinous.cinema.sys.ui;

import com.LuMinous.cinema.sys.action.UserAction;
import com.LuMinous.cinema.sys.entity.User;
import com.LuMinous.cinema.sys.starter.CinemaClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

public class LoginFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel;

    public LoginFrame() {
        setTitle("影院选票系统");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(420, 380);
        setLocationRelativeTo(null);
        setResizable(false);

        cardPanel = new JPanel(cardLayout);
        cardPanel.add(createLoginPanel(), "login");
        cardPanel.add(createRegisterPanel(), "register");
        cardPanel.add(createPasswordBackPanel(), "passwordBack");
        cardPanel.add(createUnfrozenPanel(), "unfrozen");

        cardLayout.show(cardPanel, "login");
        add(cardPanel);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel title = new JLabel("用户登录", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("账号："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("密码："), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        form.add(passwordField, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton loginBtn = new JButton("登录");
        JButton toRegisterBtn = new JButton("去注册");
        JButton toPwdBackBtn = new JButton("找回密码");
        JButton toUnfrozenBtn = new JButton("解冻申请");

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "账号和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Map<String, Object> result = UserAction.login(username, password);
            if (result == null) {
                JOptionPane.showMessageDialog(this, "连接服务器失败", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int process = (int) result.get("process");
            if (process == 1) {
                User user = (User) result.get("user");
                CinemaClient.setCurrentUser(user);
                dispose();
                new MainFrame().setVisible(true);
            } else {
                String msg;
                if (process == 0) msg = "账号或密码错误";
                else if (process == -1) msg = "账号不存在，请先注册";
                else msg = "账号已被冻结，请申请解冻";
                JOptionPane.showMessageDialog(this, msg, "登录失败", JOptionPane.WARNING_MESSAGE);
            }
        });

        toRegisterBtn.addActionListener(e -> cardLayout.show(cardPanel, "register"));
        toPwdBackBtn.addActionListener(e -> cardLayout.show(cardPanel, "passwordBack"));
        toUnfrozenBtn.addActionListener(e -> cardLayout.show(cardPanel, "unfrozen"));

        btnPanel.add(loginBtn);
        btnPanel.add(toRegisterBtn);
        btnPanel.add(toPwdBackBtn);
        btnPanel.add(toUnfrozenBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel title = new JLabel("用户注册", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("账号："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("密码："), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        form.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("安全码："), gbc);
        gbc.gridx = 1;
        JTextField securityField = new JTextField(15);
        form.add(securityField, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton regBtn = new JButton("注册");
        JButton backBtn = new JButton("返回登录");

        regBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String securityCode = securityField.getText().trim();
            if (username.isEmpty() || password.isEmpty() || securityCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "所有字段不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int result = UserAction.register(username, password, securityCode);
            if (result == 1) {
                JOptionPane.showMessageDialog(this, "注册成功");
                cardLayout.show(cardPanel, "login");
            } else if (result == -1) {
                JOptionPane.showMessageDialog(this, "账号已被注册", "注册失败", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "注册失败，请稍后重试", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(cardPanel, "login"));
        btnPanel.add(regBtn);
        btnPanel.add(backBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createPasswordBackPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel title = new JLabel("找回密码", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("账号："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("安全码："), gbc);
        gbc.gridx = 1;
        JTextField securityField = new JTextField(15);
        form.add(securityField, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton submitBtn = new JButton("找回密码");
        JButton backBtn = new JButton("返回登录");

        submitBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String securityCode = securityField.getText().trim();
            if (username.isEmpty() || securityCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "账号和安全码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String result = UserAction.getPasswordBack(username, securityCode);
            if (result == null) {
                JOptionPane.showMessageDialog(this, "安全码不正确", "找回失败", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "您的密码为：" + result);
                cardLayout.show(cardPanel, "login");
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(cardPanel, "login"));
        btnPanel.add(submitBtn);
        btnPanel.add(backBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createUnfrozenPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel title = new JLabel("解冻申请", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("账号："), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("理由："), gbc);
        gbc.gridx = 1;
        JTextField reasonField = new JTextField(15);
        form.add(reasonField, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton submitBtn = new JButton("提交申请");
        JButton backBtn = new JButton("返回登录");

        submitBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String reason = reasonField.getText().trim();
            if (username.isEmpty() || reason.isEmpty()) {
                JOptionPane.showMessageDialog(this, "账号和理由不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int result = UserAction.unfrozenApply(username, reason);
            if (result == 1) {
                JOptionPane.showMessageDialog(this, "解冻申请已发送");
                cardLayout.show(cardPanel, "login");
            } else if (result == -1) {
                JOptionPane.showMessageDialog(this, "账号未被冻结，无需申请", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "申请发送失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(cardPanel, "login"));
        btnPanel.add(submitBtn);
        btnPanel.add(backBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }
}