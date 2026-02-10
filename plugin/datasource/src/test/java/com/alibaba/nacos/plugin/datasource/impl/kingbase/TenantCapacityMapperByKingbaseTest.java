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

class TenantCapacityMapperByKingbaseTest {

    private TenantCapacityMapperByKingbase tenantCapacityMapperByKingbase;

    private MapperContext context;

    private Timestamp gmtModified;

    @BeforeEach
    void setUp() throws Exception {
        tenantCapacityMapperByKingbase = new TenantCapacityMapperByKingbase();
        context = new MapperContext();
        gmtModified = new Timestamp(System.currentTimeMillis());
    }

    @Test
    void testSelect() {
        String tenantId = "tenantId";
        context.putWhereParameter(FieldConstant.TENANT_ID, tenantId);
        // KingBase 使用双引号转义关键字 "usage"
        MapperResult result = tenantCapacityMapperByKingbase.select(context);
        assertEquals("SELECT id, quota, \"usage\", max_size, max_aggr_count, max_aggr_size, tenant_id FROM tenant_capacity "
                + "WHERE tenant_id = ?", result.getSql());
        assertEquals(1, result.getParamList().size());
        assertEquals(tenantId, result.getParamList().get(0));
    }

    @Test
    void testIncrementUsageWithDefaultQuotaLimit() {
        context.putWhereParameter(FieldConstant.TENANT_ID, "tenantId");
        context.putWhereParameter(FieldConstant.USAGE, 100);
        context.putUpdateParameter(FieldConstant.GMT_MODIFIED, gmtModified);
        // KingBase 使用双引号转义关键字 "usage"
        MapperResult result = tenantCapacityMapperByKingbase.incrementUsageWithDefaultQuotaLimit(context);
        assertEquals(
                "UPDATE tenant_capacity SET \"usage\" = \"usage\" + 1, gmt_modified = ? WHERE tenant_id = ? AND \"usage\" < ? AND quota = 0",
                result.getSql());
        assertEquals(3, result.getParamList().size());
    }

    @Test
    void testIncrementUsageWithQuotaLimit() {
        context.putWhereParameter(FieldConstant.TENANT_ID, "tenantId");
        context.putUpdateParameter(FieldConstant.GMT_MODIFIED, gmtModified);
        // KingBase 使用双引号转义关键字 "usage"
        MapperResult result = tenantCapacityMapperByKingbase.incrementUsageWithQuotaLimit(context);
        assertEquals(
                "UPDATE tenant_capacity SET \"usage\" = \"usage\" + 1, gmt_modified = ? WHERE tenant_id = ? AND \"usage\" < "
                        + "quota AND quota != 0",
                result.getSql());
        assertEquals(2, result.getParamList().size());
    }

    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.KINGBASE, tenantCapacityMapperByKingbase.getDataSource());
    }
}
