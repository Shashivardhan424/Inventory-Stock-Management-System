package com.model1;



import java.sql.Timestamp;

public class ActivityLog {


private int activity_id;
private int user_id;
private String username;
private String module;
private String action;
private String description;
private Timestamp activity_date;

public ActivityLog() {
}

public ActivityLog(int activity_id, int user_id, String username,
                   String module, String action, String description,
                   Timestamp activity_date) {
    this.activity_id = activity_id;
    this.user_id = user_id;
    this.username = username;
    this.module = module;
    this.action = action;
    this.description = description;
    this.activity_date = activity_date;
}

public int getActivity_id() {
    return activity_id;
}

public void setActivity_id(int activity_id) {
    this.activity_id = activity_id;
}

public int getUser_id() {
    return user_id;
}

public void setUser_id(int user_id) {
    this.user_id = user_id;
}

public String getUsername() {
    return username;
}

public void setUsername(String username) {
    this.username = username;
}

public String getModule() {
    return module;
}

public void setModule(String module) {
    this.module = module;
}

public String getAction() {
    return action;
}

public void setAction(String action) {
    this.action = action;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public Timestamp getActivity_date() {
    return activity_date;
}

public void setActivity_date(Timestamp activity_date) {
    this.activity_date = activity_date;
}


}
