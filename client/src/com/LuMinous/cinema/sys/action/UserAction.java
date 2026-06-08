package com.LuMinous.cinema.sys.action;

import com.LuMinous.cinema.sys.entity.*;
import com.LuMinous.cinema.sys.message.Message;
import com.LuMinous.cinema.sys.util.IdGenerator;
import com.LuMinous.cinema.sys.util.SocketUtil;

import java.util.*;

/**
 * 用户业务动作类
 * 重构说明：已从命令行交互改为纯业务逻辑方法，移除 InputUtil 和 println
 * 所有方法改为接受参数并返回结果，由 Swing UI 层调用
 */
public class UserAction {

    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @param securityCode 安全码（用于找回密码）
     * @return 1=成功, -1=账号已存在, 0=失败
     */
    public static int register(String username, String password, String securityCode) {
        User user = new User(username, password, securityCode);
        Message<User> msg = new Message<>("register", user);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 包含 process 和 user 的 Map；process: 1=成功, 0=密码错误, -1=账号不存在, -2=账号冻结
     */
    public static Map<String, Object> login(String username, String password) {
        User user = new User(username, password, null);
        Message<User> msg = new Message<>("login", user);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 找回密码
     * @param username 用户名
     * @param securityCode 安全码
     * @return 密码字符串，null 表示安全码错误
     */
    public static String getPasswordBack(String username, String securityCode) {
        User user = new User(username, null, securityCode);
        Message<User> msg = new Message<>("getPasswordBack", user);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 提交解冻申请
     * @param username 用户名
     * @param reason 解冻理由
     * @return 1=成功, -1=账号未冻结, 0=失败
     */
    public static int unfrozenApply(String username, String reason) {
        UnfrozenApply apply = new UnfrozenApply(IdGenerator.generateId(10), username, reason);
        Message<UnfrozenApply> msg = new Message<>("unfrozenApply", apply);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取所有订单（管理员用）
     * @return 订单列表，null 表示失败
     */
    public static List<Order> getOrderList() {
        Message<String> msg = new Message<>("getOrderList", null);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 获取指定用户的订单
     * @param username 用户名
     * @return 用户订单列表，null 表示失败
     */
    public static List<Order> getUserOrderList(String username) {
        Message<String> msg = new Message<>("getUserOrderList", username);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 取消订单
     * @param orderId 订单编号
     * @return 1=提交成功, -1=订单不存在, -2=订单状态不允许取消, 0=失败
     */
    public static int cancelOrder(String orderId) {
        Message<String> msg = new Message<>("canselOrder", orderId);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取待审核订单列表
     * @return 待审核订单列表
     */
    public static List<Order> getPendingOrderList() {
        Message<Integer> msg = new Message<>("getOrderList", 0);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 审核订单（管理员）
     * @param orderId 订单编号
     * @return 1=成功, 0=失败
     */
    public static int auditOrder(String orderId) {
        Message<String> msg = new Message<>("updateOrder", orderId);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 在线选座购票
     * @param planId 播放计划编号
     * @param row 座位排号
     * @param col 座位列号
     * @param username 用户名
     * @return 1=成功, 0=失败
     */
    public static int orderSeatOnline(String planId, int row, int col, String username) {
        Map<String, Object> map = new HashMap<>();
        map.put("planId", planId);
        map.put("row", row);
        map.put("col", col);
        map.put("username", username);
        Message<Map<String, Object>> msg = new Message<>("orderSeatOnline", map);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取影片列表（支持搜索）
     * @param name 影片名称（null 或空表示查询全部）
     * @return 影片列表
     */
    public static List<Film> getFilmList(String name) {
        Message<String> msg = new Message<>("getFilmList", name);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 添加影片
     * @param name 影片名称
     * @param producer 导演
     * @param description 影片描述
     * @return 1=成功, 0=失败
     */
    public static int addFilm(String name, String producer, String description) {
        Film film = new Film(IdGenerator.generateId(10), name, producer, description);
        Message<Film> msg = new Message<>("addFilm", film);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 修改影片信息
     * @param id 影片编号
     * @param name 新影片名称
     * @param producer 新导演
     * @param description 新描述
     * @return 1=成功, -1=影片不存在, 0=失败
     */
    public static int updateFilm(String id, String name, String producer, String description) {
        Film film = new Film(id, name, producer, description);
        Message<Film> msg = new Message<>("updateFilm", film);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 删除影片
     * @param id 影片编号
     * @return 1=成功, -1=影片不存在, 0=失败
     */
    public static int deleteFilm(String id) {
        Message<String> msg = new Message<>("deleteFilm", id);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取所有影厅列表
     * @return 影厅列表
     */
    public static List<FilmHall> getFilmHallList() {
        Message<String> msg = new Message<>("getFilmHallList", null);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 添加影厅
     * @param name 影厅名称
     * @param totalRow 总排数
     * @param totalCol 总列数
     * @return 1=成功, 0=失败
     */
    public static int addFilmHall(String name, int totalRow, int totalCol) {
        FilmHall hall = new FilmHall(IdGenerator.generateId(10), name, totalRow, totalCol);
        Message<FilmHall> msg = new Message<>("addFilmHall", hall);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 修改影厅信息
     * @param id 影厅编号
     * @param name 新名称
     * @param totalRow 新总排数
     * @param totalCol 新总列数
     * @return 1=成功, -1=影厅不存在, 0=失败
     */
    public static int updateFilmHall(String id, String name, int totalRow, int totalCol) {
        FilmHall hall = new FilmHall(id, name, totalRow, totalCol);
        Message<FilmHall> msg = new Message<>("updateFilmHall", hall);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 删除影厅
     * @param id 影厅编号
     * @return 1=成功, -1=影厅不存在, 0=失败
     */
    public static int deleteFilmHall(String id) {
        Message<String> msg = new Message<>("deleteFilmHall", id);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取播放计划列表（支持按影片名称搜索）
     * @param name 影片名称（null 或空表示查询全部）
     * @return 播放计划列表
     */
    public static List<FilmPlan> getFilmPlanList(String name) {
        Message<String> msg = new Message<>("getFilmPlanList", name);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 添加播放计划
     * @param filmId 影片编号
     * @param hallId 影厅编号
     * @param begin 开始时间
     * @param end 结束时间
     * @return 1=成功, -1=时间冲突, -2=影片不存在, -3=影厅不存在, 0=失败
     */
    public static int addFilmPlan(String filmId, String hallId, Date begin, Date end) {
        return addFilmPlanInternal(filmId, hallId, begin, end);
    }

    /**
     * 内部方法：添加播放计划（需先验证影片和影厅存在）
     */
    private static int addFilmPlanInternal(String filmId, String hallId, Date begin, Date end) {
        Film film = null;
        List<Film> films = getFilmList(null);
        if (films != null) {
            for (Film f : films) {
                if (f.getId().equals(filmId)) {
                    film = f;
                    break;
                }
            }
        }
        if (film == null) return -2;

        FilmHall hall = null;
        List<FilmHall> halls = getFilmHallList();
        if (halls != null) {
            for (FilmHall h : halls) {
                if (h.getId().equals(hallId)) {
                    hall = h;
                    break;
                }
            }
        }
        if (hall == null) return -3;

        FilmPlan plan = new FilmPlan(IdGenerator.generateId(10), film, hall, begin, end);
        Message<FilmPlan> msg = new Message<>("addFilmPlan", plan);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 修改播放计划时间
     * @param filmPlanId 播放计划编号
     * @param begin 新开始时间
     * @param end 新结束时间
     * @return 1=成功, -1=时间冲突, -2=计划不存在, 0=失败
     */
    public static int updateFilmPlan(String filmPlanId, Date begin, Date end) {
        FilmPlan plan = new FilmPlan(filmPlanId, null, null, begin, end);
        Message<FilmPlan> msg = new Message<>("updateFilmPlan", plan);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 删除播放计划
     * @param filmPlanId 播放计划编号
     * @return 1=成功, -1=计划不存在, 0=失败
     */
    public static int deleteFilmPlan(String filmPlanId) {
        Message<String> msg = new Message<>("deleteFilmPlan", filmPlanId);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取所有用户列表（管理员用）
     * @return 用户列表
     */
    public static List<User> getUserList() {
        Message<String> msg = new Message<>("getUserList", null);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 冻结用户（管理员）
     * @param username 用户名
     * @return 1=成功, -1=用户不存在, -2=已冻结, 0=失败
     */
    public static int frozenUser(String username) {
        Message<String> msg = new Message<>("frozenUser", username);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 处理解冻申请（管理员）
     * @param applyId 申请编号
     * @param approve 1=同意, 2=驳回
     * @return 1=成功, -1=申请已处理, -2=申请不存在, 0=失败
     */
    public static int unfrozenUser(String applyId, int approve) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", applyId);
        map.put("number", approve);
        Message<Map<String, Object>> msg = new Message<>("unfrozenUser", map);
        Integer result = SocketUtil.sendMessage(msg);
        return result == null ? 0 : result;
    }

    /**
     * 获取解冻申请列表（管理员用）
     * @return 解冻申请列表
     */
    public static List<UnfrozenApply> getUnfrozenApplyList() {
        Message<String> msg = new Message<>("getUnfrozenApplyList", null);
        return SocketUtil.sendMessage(msg);
    }
}