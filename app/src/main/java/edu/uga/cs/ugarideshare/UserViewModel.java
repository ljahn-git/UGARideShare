package edu.uga.cs.ugarideshare;

import androidx.lifecycle.ViewModel;

public class UserViewModel extends ViewModel {
    private String userId;

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }
}
