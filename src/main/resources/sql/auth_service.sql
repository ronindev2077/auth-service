

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
                         `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL COMMENT 'PK主键',
                         `tenant` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL COMMENT '租户号',
                         `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL COMMENT '账号',
                         `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL COMMENT '密码',
                         `nickname` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '昵称',
                         `gender` tinyint(1) NULL DEFAULT NULL COMMENT '性别(1：男、2：女)',
                         `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '用户头像',
                         `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '用户手机号',
                         `email` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '用户电子邮箱',
                         `user_type` int NULL DEFAULT 2 COMMENT '用户类型(1：后台、2：会员、3：代理)',
                         `agent_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '所属代理(上级代理user.id)',
                         `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用(1：启用、0：禁用)',
                         `oauth_role_id` int NULL DEFAULT NULL COMMENT '角色权限',
                         `create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '建立人员',
                         `create_at` datetime NULL DEFAULT NULL COMMENT '建立时间',
                         `update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '修改人员',
                         `update_at` datetime NULL DEFAULT NULL COMMENT '修改时间',
                         `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除标识(0:未删除;1:已删除)',
                         UNIQUE INDEX `un_username_tenant`(`username`, `tenant`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_as_cs COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES ('274afcc7931c4ecfa86490cc069d29aa', 'egtest', 'james', '$2a$10$EwApJqLJ1B9IGhhZIwJ9veh5dK8xuHGlWtTYnkOPt5Ie2K3/0HJpe', '老詹', 1, NULL, '0988123456', 'james@gmail.com', 2, NULL, 1, 2, '274afcc7931c4ecfa86490cc069d29aa', '2025-06-25 11:07:54', '274afcc7931c4ecfa86490cc069d29aa', '2025-06-25 11:07:54', 0);

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- Table structure for oauth_role
-- ----------------------------
DROP TABLE IF EXISTS `oauth_role`;
CREATE TABLE `oauth_role`  (
                               `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'PK主键',
                               `label` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL COMMENT '角色標籤',
                               `role_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT 'oauth角色类型',
                               `created_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '建立人员',
                               `created_at` datetime NULL DEFAULT NULL COMMENT '建立日期',
                               `updated_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NULL DEFAULT NULL COMMENT '更改人员',
                               `updated_at` datetime NULL DEFAULT NULL COMMENT '更改日期',
                               PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_as_cs COMMENT = 'oauth角色資料表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of oauth_role
-- ----------------------------
INSERT INTO `oauth_role` VALUES (1, 'backend', 'ROLE_ADMIN', 'james', '2025-06-25 11:29:31', 'james', '2025-06-25 11:29:31');
INSERT INTO `oauth_role` VALUES (2, 'user', 'ROLE_USER', 'james', '2025-06-25 11:29:31', 'james', '2019-09-12 13:32:18');

SET FOREIGN_KEY_CHECKS = 1;
