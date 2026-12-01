-- ============================================================
-- 脚本作用：新建 menu_api 表（菜单与接口资源多对多，含路径与方法冗余）
-- Description: Create menu_api join table with redundant path and method
-- Author: silly-ghost
-- Created: 2026-12-01
-- ============================================================

CREATE TABLE `menu_api` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `menu_id`          bigint       NOT NULL COMMENT '菜单 ID',
  `menu_name`        varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称，冗余自 menu.name',
  `api_resource_id`  bigint       NOT NULL COMMENT '接口资源 ID',
  `path`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '接口路径 pattern，冗余自 api_resource.path',
  `method`           varchar(10)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'HTTP 方法，冗余自 api_resource.method',
  `created_date`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by`       bigint       NULL DEFAULT NULL COMMENT '创建人 ID',
  `updated_date`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by`       bigint       NULL DEFAULT NULL COMMENT '更新人 ID',
  `deleted`          tinyint      NOT NULL DEFAULT 0 COMMENT '删除状态：0-未删，1-已删',
  `remark`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '菜单与接口资源关联表'
  ROW_FORMAT = Dynamic;

CREATE UNIQUE INDEX `uk_ma_menu_api`      ON `menu_api` (`menu_id` ASC, `api_resource_id` ASC) USING BTREE;
CREATE INDEX         `idx_ma_api_id`      ON `menu_api` (`api_resource_id` ASC) USING BTREE;
CREATE INDEX         `idx_ma_path_method` ON `menu_api` (`path` ASC, `method` ASC) USING BTREE;
CREATE INDEX         `idx_ma_deleted`     ON `menu_api` (`deleted` ASC) USING BTREE;
