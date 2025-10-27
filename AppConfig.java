
package com.tdmu.phonestore.app;

public class AppConfig {
    private static volatile AppConfig instance;
    private String shopName = "Cửa hàng điện thoại TDMU";
    private String semester = "HK1 2025-2026";

    private AppConfig() {}

    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) instance = new AppConfig();
            }
        }
        return instance;
    }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}
