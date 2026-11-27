package com.model2;



import java.util.List;
import com.model1.StockTransaction;
import com.model1.ActivityLog;

public interface ActivityLogDesign {

    boolean addActivity(int user_id, String username, String module,
                        String action, String description);

    List<ActivityLog> getAllActivities();

    List<ActivityLog> getActivitiesByUserId(int user_id);
}

