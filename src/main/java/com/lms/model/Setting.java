package com.lms.model;

/**
 * Một dòng trong bảng setting (gộp ROLE và CATEGORY).
 * settingType = "ROLE" hoặc "CATEGORY".
 */
public class Setting {

    public static final String TYPE_ROLE = "ROLE";
    public static final String TYPE_CATEGORY = "CATEGORY";

    private Long settingId;
    private String settingType;
    private String settingName;
    private String description;
    private Integer displayOrder;
    private String status;

    public Setting() {
    }

    public Long getSettingId() {
        return settingId;
    }

    public void setSettingId(Long settingId) {
        this.settingId = settingId;
    }

    public String getSettingType() {
        return settingType;
    }

    public void setSettingType(String settingType) {
        this.settingType = settingType;
    }

    public String getSettingName() {
        return settingName;
    }

    public void setSettingName(String settingName) {
        this.settingName = settingName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
