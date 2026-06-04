package com.LuMinous.cinema.sys.action;

import com.LuMinous.cinema.sys.entity.*;
import com.LuMinous.cinema.sys.message.Message;
import com.LuMinous.cinema.sys.util.IdGenerator;
import com.LuMinous.cinema.sys.util.InputUtil;
import com.LuMinous.cinema.sys.util.SocketUtil;

import java.util.*;

/**
 * 用户行为
 */
public class UserAction {

    /**
     * 注册
     */
    public static void register(){
        String username = InputUtil.getInputText("请输入账号：");

        String password = InputUtil.getInputText("请输入密码：");

        String securityCode = InputUtil.getInputText("请输入安全码，用于账号找回：");

        User user = new User(username,password,securityCode);
        Message<User> msg = new Message<>("register",user);
        Integer result = SocketUtil.sendMessage(msg);
        if(result != null && result == 1 ){
            System.out.println("注册成功");
        } else if (result != null && result == -1) {
            System.out.println("账号已被注册");
        } else {
            System.out.println("注册失败，请稍后重试");
        }
    }

    /**
     * 登录
     */
    public static Map<String,Object> login(){
        String username = InputUtil.getInputText("请输入账号：");
        String password = InputUtil.getInputText("请输入密码：");
        User user = new User(username,password,null);
        Message<User> msg = new Message<>("login",user);
        return SocketUtil.sendMessage(msg);
    }

    /**
     * 找回密码
     */
    public static void getPasswordBack(){
        String username = InputUtil.getInputText("请输入账号：");
        String securityCode = InputUtil.getInputText("请输入安全码：");
        User user = new User(username,null,securityCode);
        Message<User> msg = new Message<>("getPasswordBack",user);
        String result = SocketUtil.sendMessage(msg);
        if(result == null ){
            System.out.println("安全码不正确，请重试");
        }else {
            System.out.println("您的密码为：" + result);
        }
    }

    /**
     * 申请解冻
     */
    public static void unfrozenApply(){
        String username = InputUtil.getInputText("请输入账号：");
        String reason = InputUtil.getInputText("请输入理由：");
        UnfrozenApply apply = new UnfrozenApply(IdGenerator.generateId(10),username,reason);
        Message<UnfrozenApply> msg = new Message<>("unfrozenApply",apply);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){//发送失败
            System.out.println("申请发送失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("解冻申请发送成功");
        }else {
            System.out.println("账号未被冻结，无需申请");
        }

    }

    /**
     * 退出
     */
    public static void quit(){
        System.out.println("感谢使用影院选票系统");
        System.exit(0);
    }

    /**
     * 查看订单
     */
    public static void getOrderList(){
        Message<String> msg = new Message<>("getOrderList",null);
        List<Order> orders = SocketUtil.sendMessage(msg);
        if(orders == null || orders.isEmpty()){
            System.out.println("当前并无订单信息");
        }else {
            System.out.println("订单编号\t\t\t影片名称\t开始时间\t\t\t\t结束时间\t\t\t\t座位信息\t\t订单用户\t订单状态");
            orders.forEach(System.out::println);
        }
    }

    /**
     * 查看用户订单
     */
    public static void getUserOrderList(String username){
        Message<String> msg = new Message<>("getUserOrderList",username);
        List<Order> orders = SocketUtil.sendMessage(msg);
        if(orders == null || orders.isEmpty()){
            System.out.println("当前并无订单信息");
        }else {
            System.out.println("订单编号\t\t\t影片名称\t开始时间\t\t\t\t结束时间\t\t\t\t座位信息\t\t订单用户\t订单状态");
            orders.forEach(System.out::println);
        }

    }

    /**
     * 取消订单
     */
    public static void canselOrder(){
        String orderId = InputUtil.getInputText("请输入订单编号：");
        Message<String> msg = new Message<>("canselOrder",orderId);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("订单取消失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("订单取消申请已发送");
        }else if  (result == -1){
            System.out.println("未找到与\"" + orderId + "\"相关的订单");
        }else {
            System.out.println("订单正在取消中或者已退订");
        }

    }

    /**
     * 审核订单
     */
    public static void auditOrder(){
        Message<Integer> msg = new Message<>("getOrderList",0);
        List<Order> orders = SocketUtil.sendMessage(msg);
        if(orders == null || orders.isEmpty()){
            System.out.println("当前并无可审核订单");
        }else {
            System.out.println("订单编号\t\t\t影片名称\t开始时间\t\t\t\t结束时间\t\t\t\t座位信息\t\t订单用户\t订单状态");
            orders.forEach(System.out::println);
            while (true){
                String orderId = InputUtil.getInputText("请输入订单编号：");
                boolean exists = orders.stream().anyMatch(order -> order.getId().equals(orderId));
                if(exists){
                    Message<String> auditMsg = new Message<>("updateOrder",orderId);
                    Integer result = SocketUtil.sendMessage(auditMsg);
                    if(result == null || result == 0){
                        System.out.println("审核失败，请稍后重试");
                    }else {
                        System.out.println("审核成功");
                    }
                    break;
                }else {
                    System.out.println("订单编号输入有误");
                }
            }

        }


    }

    /**
     * 在线订座
     */
    public static void orderSeatOnline(String username){
        Message<String> msg = new Message<>("getFilmPlanList",null);
        List<FilmPlan> plans = SocketUtil.sendMessage(msg);
        if(plans == null || plans.size() == 0){
            System.out.println("暂无影票售卖");
        }else{
            System.out.println("============================");
            System.out.println("播放计划编号\t\t影片名称\t影片描述\t影厅名称\t开始时间\t\t\t\t结束时间\t\t\t\t余票");
            plans.forEach(System.out::println);
            while(true){
                String planId = InputUtil.getInputText("请输入播放计划编号：");
                Optional<FilmPlan> opt = plans.stream().filter(plan -> plan.getId().equals(planId)).findFirst();
                if(opt.isPresent()){
                    FilmPlan plan = opt.get();
                    FilmHall hall = plan.getFilmHall();
                    if(hall.getRestTicket()>0){
                        hall.showSeats();
                        while(true){
                            int row = InputUtil.getInputInteger("请输入排号：",0,hall.getTotalRow()-1);
                            int col = InputUtil.getInputInteger("请输入列号：",0,hall.getTotalCol()-1);

                            if(hall.hasOwner(row,col)){//如果座位已经售卖
                                System.out.println("座位：第"+row + "排 第" +col+"列已售卖");
                            }else {
                                Map<String,Object> map = new HashMap<>();
                                map.put("planId",planId);
                                map.put("row",row);
                                map.put("col",col);
                                map.put("username",username);
                                Message<Map<String,Object>> orderMsg = new Message<>("orderSeatOnline",map);
                                Integer result = SocketUtil.sendMessage(orderMsg);
                                if(result == null || result == 0){
                                    System.out.println("座位订购失败，请稍后再试");
                                }else {
                                    System.out.println("座位订购成功");
                                }
                                break;


                            }
                        }
                    }else {
                        System.out.println("所选场次影票已售完");
                    }
                    break;

                }else {
                    System.out.println("播放计划输入有误，请重新输入");
                }
            }
        }


    }

    /**
     * 查看影片
     */
    public static void getFilmList(){

        System.out.println("============================");
        System.out.println("1.查看所有影片");
        System.out.println("2.搜索影片");
        System.out.println("3.返回");
        int index = InputUtil.getInputInteger("请输入菜单编号：",1,3);
        System.out.println("============================");
        Message<String> msg;
        String name = "";
        if(index == 1){
            msg = new Message<>("getFilmList",null);
        } else if (index == 2) {
            name = InputUtil.getInputText("请输入影片名称：");
            msg = new Message<>("getFilmList",name);
        }else return;
        List<Film> films = SocketUtil.sendMessage(msg);
        if(films == null || films.isEmpty()){
            if(index == 1){
                System.out.println("当前没有任何电影");
            }else{
                System.out.println("未找到与\"" + name + "\"相关的影片信息");
            }
        }else {
            System.out.println("============================");
            System.out.println("影片编号\t\t\t影片名称\t导演\t影片描述");
            films.forEach(System.out::println);
        }

    }

    /**
     * 添加影片
     */
    public static void addFilm(){
        String name = InputUtil.getInputText("请输入影片名称：");
        String producer = InputUtil.getInputText("请输入导演：");
        String description = InputUtil.getInputText("请输入影片描述：");
        Film film = new Film(IdGenerator.generateId(10) ,name,producer,description);
        Message<Film> msg = new Message<>("addFilm",film);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("添加失败，请稍后重试");
        }else {
            System.out.println("添加成功");
        }

    }

    /**
     * 修改影片
     */
    public static void updateFilm(){
        String id = InputUtil.getInputText("请输入影片编号：");
        String name = InputUtil.getInputText("请输入修改后的影片名称：");
        String producer = InputUtil.getInputText("请输入修改后的导演：");
        String description = InputUtil.getInputText("请输入修改后的影片描述：");
        Film film = new Film(id ,name,producer,description);
        Message<Film> msg = new Message<>("updateFilm",film);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("修改失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("修改成功");
        }else {
            System.out.println("未找到与\"" + id +"\"相关的影片信息");
        }
    }

    /**
     * 删除影片
     */
    public static void deleteFilm(){
        String id = InputUtil.getInputText("请输入影片编号：");
        Message<String> msg = new Message<>("deleteFilm",id);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("删除失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("删除成功");
        }else {
            System.out.println("未找到与\"" + id +"\"相关的影片信息");
        }


    }

    /**
     * 查看影厅
     */
    public static void getFilmHallList(){
        Message<String> msg = new Message<>("getFilmHallList",null);
        List<FilmHall> halls = SocketUtil.sendMessage(msg);
        if(halls == null || halls.isEmpty()){
            System.out.println("暂无影厅信息");
        }else {
            System.out.println("============================");
            System.out.println("影厅编号\t\t\t影厅名称\t座位数");
            halls.forEach(System.out::println);
        }

    }

    /**
     * 添加影厅
     */
    public static void addFilmHall(){
        String name = InputUtil.getInputText("请输入影厅名称：");
        int totalRow = InputUtil.getInputInteger("请输入影厅总排数：",1,100);
        int totalCol = InputUtil.getInputInteger("请输入影厅总列数：",1,100);
        FilmHall hall = new FilmHall(IdGenerator.generateId(10),name,totalRow,totalCol);
        Message<FilmHall> msg = new Message<>("addFilmHall",hall);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("添加失败，请稍后重试");
        }else{
            System.out.println("添加成功");
        }

    }

    /**
     * 修改影厅
     */
    public static void updateFilmHall(){
        String id = InputUtil.getInputText("请输入影厅编号：");
        String name = InputUtil.getInputText("请输入修改后影厅名称：");
        int totalRow = InputUtil.getInputInteger("请输入修改后影厅总排数：",1,100);
        int totalCol = InputUtil.getInputInteger("请输入修改后影厅总列数：",1,100);
        FilmHall hall = new FilmHall(id,name,totalRow,totalCol);
        Message<FilmHall> msg = new Message<>("updateFilmHall",hall);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("修改失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("修改成功");
        }else {
            System.out.println("未找到与\"" + id +"\"相关的影厅信息");
        }
    }

    /**
     * 删除影厅
     */
    public static void deleteFilmHall(){
        String id = InputUtil.getInputText("请输入影厅编号：");
        Message<String> msg = new Message<>("deleteFilmHall",id);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("删除失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("删除成功");
        }else {
            System.out.println("未找到与\"" + id +"\"相关的影厅信息");
        }
    }

    /**
     * 查看播放计划
     */
    public static void getFilmPlanList(){
        System.out.println("============================");
        System.out.println("1.查看所有播放计划");
        System.out.println("2.搜索影片的播放计划");
        System.out.println("3.返回");
        int index = InputUtil.getInputInteger("请输入菜单编号：",1,3);
        System.out.println("============================");
        Message<String> msg;
        String name = "";
        if(index == 1){
            msg = new Message<>("getFilmPlanList",null);
        } else if (index == 2) {
            name = InputUtil.getInputText("请输入影片名称：");
            msg = new Message<>("getFilmPlanList",name);
        }else return;
        List<FilmPlan> plans = SocketUtil.sendMessage(msg);
        if(plans == null || plans.isEmpty()){
            if(index == 1){
                System.out.println("当前没有播放计划");
            }else{
                System.out.println("未找到与\"" + name + "\"相关的播放计划");
            }
        }else {
            System.out.println("============================");
            System.out.println("播放计划编号\t\t影片名称\t影片描述\t影厅名称\t开始时间\t\t\t\t结束时间\t\t\t\t余票");
            plans.forEach(System.out::println);
        }
    }

    /**
     * 添加播放计划
     */
    public static void addFilmPlan(){
        Message<String> searchFilmMsg = new Message<>("getFilmList",null);
        List<Film> films = SocketUtil.sendMessage(searchFilmMsg);
        if(films == null || films.isEmpty()){
            System.out.println("当前并未可播放的影片信息");
        }else{
            while (true){
                System.out.println("============================");
                System.out.println("影片编号\t\t\t影片名称\t导演\t影片描述");
                films.forEach(System.out::println);
                String filmId = InputUtil.getInputText("请输入要播放的影片编号：");
                Optional<Film> opt = films.stream().filter(f -> f.getId().equals(filmId)).findFirst();
                if(opt.isPresent()){
                    Film film = opt.get();//选择影片
                    Message<String> searchFilmHallMsg = new Message<>("getFilmHallList",null);
                    List<FilmHall> halls = SocketUtil.sendMessage(searchFilmHallMsg);
                    if(halls == null || halls.isEmpty()){
                        System.out.println("当前并无可使用的影厅");
                    }else {
                        while (true){
                            System.out.println("============================");
                            System.out.println("影厅编号\t\t\t影厅名称\t座位数");
                            halls.forEach(System.out::println);
                            String filmHallId = InputUtil.getInputText("请输入要播放的影厅编号：");
                            Optional<FilmHall> optional = halls.stream().filter(f -> f.getId().equals(filmHallId)).findFirst();
                            if(optional.isPresent()){
                                FilmHall filmHall = optional.get();

                                Date begin,end;
                                while(true){
                                    begin = InputUtil.getInputDate("请输入开始时间：");
                                    end = InputUtil.getInputDate("请输入结束时间：");
                                    if(end.before(begin)|| end.equals(begin)){
                                        System.out.println("播放时间输入有误，请重新输入");
                                    }else {
                                        break;
                                    }
                                }

                                FilmPlan plan =new FilmPlan(IdGenerator.generateId(10),film,filmHall,begin,end);
                                Message<FilmPlan> msg = new Message<>("addFilmPlan",plan);
                                Integer result = SocketUtil.sendMessage(msg);
                                if(result == null || result == 0){
                                    System.out.println("添加失败，请稍后重试");
                                }else if(result == 1){
                                    System.out.println("添加成功");
                                }else {
                                    System.out.println("播放计划时间冲突，请重新制定");
                                }
                                break;
                            }else {
                                System.out.println("影片编号输入有误请重新输入");
                            }
                        }
                    }
                    break;
                }else {
                    System.out.println("影片编号输入有误请重新输入");
                }
            }
        }
    }

    /**
     * 修改播放计划
     */
    public static void updateFilmPlan(){
        String filmPlanId = InputUtil.getInputText("请输入播放计划编号：");
        Date begin,end;
        while(true){
            begin = InputUtil.getInputDate("请输入开始时间：");
            end = InputUtil.getInputDate("请输入结束时间：");
            if(end.before(begin) || end.equals(begin)){
                System.out.println("播放时间输入有误，请重新输入");
            }else {
                break;
            }
        }

        FilmPlan plan = new FilmPlan(filmPlanId,null,null,begin,end);
        Message<FilmPlan> msg = new Message<>("updateFilmPlan",plan);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("修改失败，请稍后重试");
        }else if(result == 1){
            System.out.println("修改成功");
        }else if(result == -1){
            System.out.println("播放计划时间冲突，请重新制定");
        } else{
            System.out.println("未找到与\"" + filmPlanId +"\"相关的播放计划");
        }
    }

    /**
     * 删除播放计划
     */
    public static void deleteFilmPlan(){
        String filmPlanId = InputUtil.getInputText("请输入播放计划编号：");
        Message<String> msg = new Message<>("deleteFilmPlan",filmPlanId);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("删除失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("删除成功");
        }else {
            System.out.println("未找到与\"" + filmPlanId +"\"相关的播放计划");
        }
    }

    /**
     * 查看用户
     */
    public static void getUserList(){
        Message<String> msg = new Message<>("getUserList",null);
        List<User> users = SocketUtil.sendMessage(msg);
        if(users == null || users.isEmpty()){
            System.out.println("用户列表获取失败");
        }else {
            System.out.println("账号\t\t角色\t状态");
            users.forEach(System.out::println);
        }

    }

    /**
     * 冻结用户
     */
    public static void frozenUser(){
        String userName = InputUtil.getInputText("请输入要冻结的用户名称：");
        Message<String> msg = new Message<>("frozenUser",userName);
        Integer result = SocketUtil.sendMessage(msg);
        if(result == null || result == 0){
            System.out.println("冻结失败，请稍后重试");
        } else if (result == 1) {
            System.out.println("冻结成功");
        }else if(result == -1){
            System.out.println("未找到与\"" + userName +"\"相关的影用户信息");
        } else{
            System.out.println("账号\"" +  userName +"\"已被冻结");
        }
    }

    /**
     * 解冻用户
     */
    public static void unfrozenUser(){
        Message<String> msg = new Message<>("getUnfrozenApplyList",null);
        List<UnfrozenApply> applies = SocketUtil.sendMessage(msg);
        if(applies == null || applies.isEmpty()){
            System.out.println("当前暂无解冻申请");
        }else {
            System.out.println("编号\t账号\t\t原因\t状态");
            applies.forEach(System.out::println);
            String id = InputUtil.getInputText("解冻申请编号：");
            int number = InputUtil.getInputInteger("是否同意该条申请\n1.同意\n2.驳回\n",1,2);
            Map<String,Object> map = new HashMap<>();
            map.put("id",id);
            map.put("number",number);
            Message<Map<String,Object>> msg2 = new Message<>("unfrozenUser",map);
            Integer result = SocketUtil.sendMessage(msg2);
            if(result == null || result == 0){
                System.out.println("解冻失败，请稍后重试");
            }else if(result == 1){
                System.out.println("解冻成功");
            }else if(result == -1){
                System.out.println("该申请已处理");
            }else {
                System.out.println("未找到与\"" + id +"\"相关的申请信息");
            }
        }
    }

    /**
     * 查看解冻申请
     */
    public static void getUnfrozenApplyList(){
        Message<String> msg = new Message<>("getUnfrozenApplyList",null);
        List<UnfrozenApply> applies = SocketUtil.sendMessage(msg);
        if(applies == null || applies.isEmpty()){
            System.out.println("当前暂无解冻申请");
        }else {
            System.out.println("编号\t\t\t账号\t原因\t\t状态");
            applies.forEach(System.out::println);
        }
    }
}
