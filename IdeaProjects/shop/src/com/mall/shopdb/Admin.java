package com.mall.shopdb; // 确认包名是正确的
import java.io.Serializable; // 1. 引入这个包

public class Admin implements Serializable{
    private String supername; // 管理员用户名 (原系统中的 supername)
    private String password;  // 密码
    private static final long serialVersionUID = 1L;

    public Admin(String supername, String password) {
        this.supername = supername;
        this.password = password;
    }

    public String getSupername() {
        return supername;
    }

    public void setSupername(String supername) {
        this.supername = supername;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}