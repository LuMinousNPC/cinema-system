# 影院管理系统（Cinema Management System）

> 基于 Java C/S 架构的影院管理系统，采用 Swing 图形界面，支持影片管理、影厅管理、播放计划、在线选座购票等功能。

---

## 📋 项目简介

本项目是一个完整的**影院管理系统**，采用 **Client-Server 架构**，通过 **Socket 网络通信** 实现客户端与服务端的交互，支持多客户端并发连接。客户端采用 **Swing** 图形界面，提供友好的用户操作体验。

### ✨ 功能特性

| 模块 | 功能 | 普通用户 | 管理员 |
|------|------|:--------:|:------:|
| 账户管理 | 注册、登录、找回密码、解冻申请 | ✓ | ✓ |
| 影片管理 | 查看影片、模糊搜索、添加/修改/删除影片 | ✓ | ✓ |
| 影厅管理 | 查看影厅、添加/修改/删除影厅 | ✓ | ✓ |
| 播放计划 | 查看排片、添加/修改/删除排期、时间冲突检测 | ✓ | ✓ |
| 在线购票 | 可视化选座、在线订座 | ✓ | ✗ |
| 订单管理 | 查看订单、取消订单、审核订单 | ✓ | ✓ |
| 用户管理 | 查看用户列表、冻结/解冻用户、审核解冻申请 | ✗ | ✓ |

---

## 🛠️ 技术栈

| 技术 | 说明 |
|------|------|
| **语言** | Java 8+ |
| **网络通信** | Socket / ServerSocket |
| **数据序列化** | ObjectOutputStream / ObjectInputStream |
| **多线程** | Thread + ReentrantReadWriteLock |
| **数据持久化** | 本地文件序列化（.obj） |
| **GUI框架** | Swing |

---

## 📁 项目结构

```
cinema-system/
├── .gitignore
├── README.md
├── client/                           # 客户端（Swing界面）
│   ├── src/com/LuMinous/cinema/sys/
│   │   ├── starter/CinemaClient.java # 客户端入口
│   │   ├── action/UserAction.java    # 业务动作处理
│   │   ├── ui/                       # Swing界面组件
│   │   │   ├── LoginFrame.java       # 登录窗口
│   │   │   └── MainFrame.java        # 主窗口（含各功能面板）
│   │   ├── entity/                   # 实体类（与服务端共享）
│   │   ├── message/Message.java      # 消息协议
│   │   └── util/                     # 工具类
│   │       ├── SocketUtil.java
│   │       ├── DateUtil.java
│   │       └── IdGenerator.java
│   ├── out/                          # 编译输出
│   └── cinema-client.jar
└── server/                           # 服务端
    ├── src/com/LuMinous/cinema/sys/
    │   ├── starter/CinemaServer.java       # 服务端入口
    │   ├── task/MessageProcessTask.java    # 消息处理任务
    │   ├── entity/                         # 实体类
    │   ├── message/Message.java            # 消息协议
    │   └── util/                           # 工具类
    │       ├── SocketUtil.java
    │       ├── FileUtil.java               # 文件持久化
    │       ├── DateUtil.java
    │       └── IdGenerator.java
    ├── out/                                # 编译输出
    └── data/                               # 数据文件（运行时生成）
        ├── user.obj
        ├── film.obj
        ├── filmHall.obj
        ├── filmPlan.obj
        ├── ORDER.obj
        └── unfrozenApply.obj
```

---

## 🚀 快速开始

### 环境要求

- JDK 8 或更高版本
- 端口 8888 未被占用

### 运行步骤

1. **启动服务端**

```bash
cd server
java -cp out/production/cinema-server com.LuMinous.cinema.sys.starter.CinemaServer
```

服务端启动后会监听 `localhost:8888` 端口。

2. **启动客户端**（可启动多个客户端）

```bash
cd client
java -cp out/production/cinema-client com.LuMinous.cinema.sys.starter.CinemaClient
```

### 使用预编译 JAR（可选）

```bash
# 启动服务端
java -jar server/cinema-server.jar

# 启动客户端
java -jar client/cinema-client.jar
```

---

## 📖 使用说明

### 1. 登录界面

运行客户端后，首先显示登录窗口：
- 输入用户名和密码进行登录
- 支持注册新用户
- 支持找回密码（需要安全码）

### 2. 主界面

登录成功后进入主窗口，根据用户角色显示不同功能标签页：

#### 管理员功能

| 标签页 | 功能 |
|--------|------|
| 影片管理 | 添加、修改、删除影片信息 |
| 影厅管理 | 管理影厅座位布局 |
| 播放计划管理 | 为影片安排放映场次，系统自动检测时间冲突 |
| 用户管理 | 查看用户列表、冻结/解冻用户、审核解冻申请 |
| 订单管理 | 查看所有订单、审核取消订单申请 |

#### 普通用户功能

| 标签页 | 功能 |
|--------|------|
| 购买影票 | 查看播放计划、可视化选座购票 |
| 我的订单 | 查看个人订单、取消订单 |

### 3. 在线选座流程

1. 在「购买影票」页面选择播放计划
2. 点击「选座」按钮打开座位选择窗口
3. 可视化座位图：绿色表示可选，红色表示已售
4. 点击可选座位（■）进行选择
5. 确认选择完成购票

---

## 🔧 核心技术亮点

### 1. 多线程并发处理

服务端为每个客户端连接创建独立线程，使用 `ReentrantReadWriteLock` 保证并发安全：

```java
private static final ReadWriteLock rwLock = new ReentrantReadWriteLock();

// 查询时加读锁（允许多线程同时读）
rwLock.readLock().lock();
// ... 查询操作
rwLock.readLock().unlock();

// 写操作时加写锁（互斥写入）
rwLock.writeLock().lock();
// ... 写入操作
rwLock.writeLock().unlock();
```

### 2. 自定义通信协议

使用泛型 `Message<T>` 封装通信数据：

```java
public class Message<T> implements Serializable {
    private String action;  // 动作标识
    private T data;         // 业务数据
}
```

### 3. 序列化数据持久化

通过 `ObjectOutputStream` 将对象序列化到本地文件：

```java
public static <T> boolean saveData(List<T> dataList, String path) {
    try (ObjectOutputStream oos = new ObjectOutputStream(
            new FileOutputStream(path))) {
        oos.writeObject(dataList);
        return true;
    } catch (Exception e) {
        return false;
    }
}
```

### 4. 时间冲突检测

播放计划添加时自动检测时间冲突：

```java
public static Boolean isConflictPlan(FilmPlan plan1, FilmPlan plan2){
    // 同一影厅且时间重叠则冲突
    if (plan1.getFilmHall().getId().equals(plan2.getFilmHall().getId())) {
        boolean notOverlap = end2.before(begin1) || begin2.after(end1);
        return !notOverlap;
    }
    return false;
}
```

### 5. Swing 界面控制

客户端采用 Swing 实现图形界面，主要组件设计：

```java
// 登录窗口
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn, registerBtn, forgotBtn;
}

// 主窗口（标签页布局）
public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    // 各功能面板
    private FilmManagementPanel filmPanel;
    private FilmHallManagementPanel hallPanel;
    private FilmPlanManagementPanel planPanel;
    private BuyTicketPanel buyTicketPanel;
    private UserOrderPanel orderPanel;
    private AdminOrderPanel adminOrderPanel;
    private UserManagementPanel userPanel;
}

// 可视化座位按钮
class SeatButton extends JButton {
    private int row, col;
    private boolean occupied;
    
    SeatButton(int row, int col, boolean occupied) {
        super("■");  // 座位显示符号
        this.occupied = occupied;
        setBackground(occupied ? Color.RED : Color.GREEN);
    }
}
```

**界面特点：**
- **标签页布局**：使用 `JTabbedPane` 实现功能模块切换
- **事件驱动**：通过 `ActionListener` 处理用户交互
- **动态数据绑定**：查询数据后动态渲染表格和控件
- **模态对话框**：用于添加/修改记录的弹窗交互

---


## 📝 许可证

MIT License

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

**作者**：LuMinous  
**日期**：2026年