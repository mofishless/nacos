/*
 * Copyright 1999-2022 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.nacos.plugin.datasource.impl.kingbase;

import com.alibaba.nacos.plugin.datasource.constants.DataSourceConstant;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupCapacityMapperByKingbaseTest {

    private GroupCapacityMapperByKingbase groupCapacityMapperByKingbase;

    private MapperContext context;

    private Timestamp gmtModified;

    @BeforeEach
    void setUp() throws Exception {
        groupCapacityMapperByKingbase = new GroupCapacityMapperByKingbase();
        context = new MapperContext();
        gmtModified = new Timestamp(System.currentTimeMillis());
    }

    @Test
    void testSelect() {
        String groupId = "groupId";
        context.putWhereParameter(FieldConstant.GROUP_ID, groupId);
        // KingBase 使用双引号转义关键字 "usage"
        MapperResult result = groupCapacityMapperByKingbase.select(context);
        assertEquals("SELECT id, quota, \"usage\", max_size, max_aggr_count, max_aggr_size, group_id FROM group_capacity "
                + "WHERE group_id = ?", result.getSql());
        assertEquals(1, result.getParamList().size());
        assertEquals(groupId, result.getParamList().get(0));
    }

    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.KINGBASE, groupCapacityMapperByKingbase.getDataSource());
    }
}
