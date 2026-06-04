package com.LuMinous.cinema.sys.starter;

import com.LuMinous.cinema.sys.action.UserAction;
import com.LuMinous.cinema.sys.entity.User;
import com.LuMinous.cinema.sys.menu.Menu;
import com.LuMinous.cinema.sys.menu.MenuManager;
import com.LuMinous.cinema.sys.util.InputUtil;

import java.util.List;
import java.util.Map;

/**
 * 影院客户端
 */
public class CinemaClient {

    private static User currentUser;

    static void main(String[] args) {
        showInterface(MenuManager.LOGIN_MENU);

    }

    /**
     * 展示界面
     */
    private static void showInterface(Menu[] menus){
        MenuManager.showMenu(menus);
        int number = InputUtil.getInputInteger("请输入菜单编号：",1,menus.length);
        Menu select = menus[number-1];
        switch (select.getAction()){
            case "login":
                Map<String,Object> result = UserAction.login();
                if(result == null){//登录失败
                    System.out.println("账号或密码错误，请稍后重试");
                    showInterface(MenuManager.LOGIN_MENU);
                }else {
                    int process =(int)result.get("process");
                    if(process==1){//登录成功
                        currentUser = (User) result.get("user");
                        Menu[] mainMains = currentUser.isManager() ? MenuManager.MANAGER_MENU : MenuManager.USER_MENU;
                        showInterface(mainMains);
                    }else {
                        String msg;
                        if(process==0){//账号或密码错误
                            msg ="账号或密码错误，请稍后重试";
                        }else if(process==-1){//账号不存在
                            msg ="账号不存在,请先注册";
                        }else {//账号已被冻结
                            msg ="账号已被冻结，请申请解冻";
                        }
                        System.out.println(msg);
                        showInterface(MenuManager.LOGIN_MENU);
                    }


                }
                showInterface(MenuManager.USER_MENU);
                break;
            case "register":
                UserAction.register();
                showInterface(MenuManager.LOGIN_MENU);
                break;
            case "getPasswordBack":
                UserAction.getPasswordBack();
                showInterface(MenuManager.LOGIN_MENU);
                break;
            case "unfrozenApply":
                UserAction.unfrozenApply();
                showInterface(MenuManager.LOGIN_MENU);
                break;
            case "quit":
                UserAction.quit();
                break;
            case "showChildren":
                List<Menu> children = select.getChildren();
                Menu[] childMenus = children.toArray(new Menu[children.size()]);
                showInterface(childMenus);
                break;
            case "goBackLogin":
                showInterface(MenuManager.LOGIN_MENU);
                break;
            case "goBackMain":
                showInterface(MenuManager.USER_MENU);
                break;
            case"adminGoBackMain":
                showInterface(MenuManager.MANAGER_MENU);
                break;
            case"addFilm"://增加影片
                UserAction.addFilm();
                showSiblingMenus(select);
                break;
            case"updateFilm"://修改影片
                UserAction.updateFilm();
                showSiblingMenus(select);
                break;
            case"deleteFilm"://删除影片
                UserAction.deleteFilm();
                showSiblingMenus(select);
                break;
            case"getFilmList"://查看影片
                UserAction.getFilmList();
                showSiblingMenus(select);
                break;
            case"addFilmHall"://增加影厅
                UserAction.addFilmHall();
                showSiblingMenus(select);
                break;
            case"updateFilmHall"://修改影厅
                UserAction.updateFilmHall();
                showSiblingMenus(select);
                break;
            case"deleteFilmHall"://删除影厅
                UserAction.deleteFilmHall();
                showSiblingMenus(select);
                break;
            case"getFilmHallList"://查看影厅
                UserAction.getFilmHallList();
                showSiblingMenus(select);
                break;
            case"addFilmPlan"://增加播放计划
                UserAction.addFilmPlan();
                showSiblingMenus(select);
                break;
            case"updateFilmPlan"://修改播放计划
                UserAction.updateFilmPlan();
                showSiblingMenus(select);
                break;
            case"deleteFilmPlan"://删除播放计划
                UserAction.deleteFilmPlan();
                showSiblingMenus(select);
                break;
            case"getFilmPlanList"://查看播放计划
                UserAction.getFilmPlanList();
                showSiblingMenus(select);
                break;
            case"getUserList"://查看用户列表
                UserAction.getUserList();
                showSiblingMenus(select);
                break;
            case"frozenUser"://冻结用户
                UserAction.frozenUser();
                showSiblingMenus(select);
                break;
            case"unfrozenUser"://解冻用户
                UserAction.unfrozenUser();
                showSiblingMenus(select);
                break;
            case"getUnfrozenApplyList"://查看用户解冻申请
                UserAction.getUnfrozenApplyList();
                showSiblingMenus(select);
                break;
            case"getOrderList"://查看订单
                UserAction.getOrderList();
                showSiblingMenus(select);
                break;
            case"getUserOrderList"://查看用户订单
                UserAction.getUserOrderList(currentUser.getUsername());
                showSiblingMenus(select);
                break;
            case"canselOrder"://取消订单
                UserAction.canselOrder();
                showSiblingMenus(select);
                break;
            case"auditOrder"://审核订单
                UserAction.auditOrder();
                showSiblingMenus(select);
                break;
            case"orderSeatOnline"://在线订座
                UserAction.orderSeatOnline(currentUser.getUsername());
                showSiblingMenus(select);
                break;




            default://其他子菜单操作，需要重新展示与该子菜单同级的子菜单信息
                showSiblingMenus(select);
                break;
        }
    }

    /**
     * 展示与所选子菜单同级的子菜单列表
     */
    private static void showSiblingMenus(Menu menu){
        Menu parent = menu.getParent();
        List<Menu> children = parent.getChildren();
        Menu[] menus = children.toArray(new Menu[children.size()]);
        showInterface(menus);
    }






}
