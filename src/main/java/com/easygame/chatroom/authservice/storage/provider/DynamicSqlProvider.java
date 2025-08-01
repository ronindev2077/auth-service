package com.easygame.chatroom.authservice.storage.provider;


import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

public class DynamicSqlProvider {

    public String getAccountSql(Map<String, String> map) {
        String sql = new SQL() {
            {
                SELECT("* ");
                FROM(map.get("tableName"));
                WHERE("username ='" + map.get("username") + "'");
            }
        }.toString();
        return sql;
    }
}

