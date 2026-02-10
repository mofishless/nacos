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

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.alibaba.nacos.plugin.datasource.constants.DataSourceConstant;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HistoryConfigInfoMapperByKingbaseTest {

    String dataId = "dataId";

    String groupId = "groupId";

    String tenantId = "tenantId";

    Timestamp startTime = new Timestamp(System.currentTimeMillis());

    int limitSize = 10;

    MapperContext context;

    private HistoryConfigInfoMapperByKingbase historyConfigInfoMapperByKingbase;

    @BeforeEach
    void setUp() throws Exception {
        historyConfigInfoMapperByKingbase = new HistoryConfigInfoMapperByKingbase();

        context = new MapperContext();
        context.putWhereParameter(FieldConstant.DATA_ID, dataId);
        context.putWhereParameter(FieldConstant.GROUP_ID, groupId);
        context.putWhereParameter(FieldConstant.TENANT_ID, tenantId);
        context.putWhereParameter(FieldConstant.START_TIME, startTime);
        context.putWhereParameter(FieldConstant.LIMIT_SIZE, limitSize);
    }

    @Test
    void testRemoveConfigHistory() {
        MapperResult result = historyConfigInfoMapperByKingbase.removeConfigHistory(context);
        assertEquals("DELETE FROM his_config_info WHERE gmt_modified < ? LIMIT ?", result.getSql());
        assertArrayEquals(new Object[] {startTime, limitSize}, result.getParamList().toArray());
    }

    @Test
    void testPageFindConfigHistoryFetchRows() {
        int startRow = 0;
        int pageSize = 5;
        context.putWhereParameter(FieldConstant.START_ROW, startRow);
        context.putWhereParameter(FieldConstant.PAGE_SIZE, pageSize);
        MapperResult result = historyConfigInfoMapperByKingbase.pageFindConfigHistoryFetchRows(context);
        // KingBase 使用 LIMIT count OFFSET offset 语法
        assertEquals(
                "SELECT nid,data_id,group_id,tenant_id,app_name,src_ip,src_user,op_type,ext_info,publish_type,gray_name,gmt_create,gmt_modified "
                        + "FROM his_config_info " + "WHERE data_id = ? AND group_id = ? AND tenant_id = ? ORDER BY nid DESC  LIMIT "
                        + pageSize + " OFFSET " + startRow,
                result.getSql());
        assertArrayEquals(CollectionUtils.list(dataId, groupId, tenantId).toArray(),
                result.getParamList().toArray());
    }

    @Test
    void testGetDataSource() {
        String dataSource = historyConfigInfoMapperByKingbase.getDataSource();
        assertEquals(DataSourceConstant.KINGBASE, dataSource);
    }
}
