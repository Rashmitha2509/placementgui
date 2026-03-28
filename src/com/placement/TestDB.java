package com.placement;

import com.placement.data.DBConnection;  // 🔥 REQUIRED

public class TestDB {
    public static void main(String[] args) {
        System.out.println(DBConnection.getConnection());
    }
}