package com.t2404e.nftservlet.entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    long user_id;
    String action;
    long target_id;
    String operation;
    String target_table;
    Map<String, String> old_data;
    Map<String, String> new_data;
    String ip_address;
    String user_agent;
}


