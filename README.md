# 影院管理系统（Cinema Management System）

> 基于 Java C/S 架构的影院管理系统，支持影片管理、影厅管理、播放计划、在线选座购票等功能。

---

## 📋 项目简介

本项目是一个完整的**影院管理系统**，采用 **Client-Server 架构**，通过 **Socket 网络通信** 实现客户端与服务端的交互，支持多客户端并发连接。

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
| **框架** | 无（原生 Java 实现） |

---

## 📁 项目结构

```
cinema-system/
├── .gitignore
├── README.md
├── client/                           # 客户端
│   ├── src/com/LuMinous/cinema/sys/
│   │   ├── starter/CinemaClient.java # 客户端入口
│   │   ├── action/UserAction.java    # 业务动作处理
│   │   ├── menu/                    # 菜单系统
│   │   │   ├── Menu.java
│   │   │   └── MenuManager.java
│   │   ├── entity/                  # 实体类（与服务端共享）
│   │   ├── message/Message.java      # 消息协议
│   │   └── util/                    # 工具类
│   │       ├── SocketUtil.java
│   │       ├── InputUtil.java
│   │       ├── DateUtil.java
│   │       └── IdGenerator.java
│   ├── out/                         # 编译输出
│   └── cinema-client.jar
└── server/                          # 服务端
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

### 1. 注册与登录

- 首次使用请先注册账号
- 管理员账号：预设管理员账号密码（可在代码中配置）
- 安全码用于找回密码，请妥善保管

### 2. 管理员功能

登录后进入管理员菜单，可进行：
- **影片管理**：添加、修改、删除影片信息
- **影厅管理**：管理影厅座位布局
- **播放计划**：为影片安排放映场次，系统自动检测时间冲突
- **用户管理**：查看用户列表、冻结/解冻用户、审核解冻申请
- **订单管理**：查看所有订单、审核取消订单申请

### 3. 普通用户功能

登录后进入用户菜单，可进行：
- **我的订单**：查看个人订单、取消订单
- **购买影票**：查看播放计划、可视化选座购票

### 4. 在线选座流程

1. 选择「购买影票」→「在线订座」
2. 查看播放计划列表，选择场次
3. 查看可视化座位图（■ 表示可选座位）
4. 输入排号和列号完成购票
5. 系统自动生成订单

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

### 4. 树形菜单结构

`Menu` 类通过自引用实现树形菜单：

```java
public class Menu {
    private List<Menu> children;  // 子菜单
    private Menu parent;          // 父菜单
}
```

---

## 📊 实体关系

```
┌────────┐       ┌───────────┐       ┌──────────┐
│  Film  │──1:N──│ FilmPlan  │──N:1──│ FilmHall │
└────────┘       └─────┬─────┘       └────┬─────┘
                       │                  │
                       │ 1:N              │ 1:N
                       ▼                  ▼
                  ┌────────┐        ┌────────┐
                  │ Order  │        │  Seat  │
                  └───┬────┘        └───┬────┘
                      │ N:1             │
                      ▼                 │
                  ┌────────┐            │
                  │  User  │◄───────────┘
                  └───┬────┘
                      │ 1:N
                      ▼
              ┌──────────────┐
              │UnfrozenApply │
              └──────────────┘
```

---

## 📝 许可证

MIT License

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

**作者**：LuMinous  
**日期**：2026年