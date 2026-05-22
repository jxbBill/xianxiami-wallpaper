package com.xxmserver.domain.query;

import lombok.Data;

@Data
public class AdministratorQuery extends PageQuery {
    private String id;
    private String username;
}

