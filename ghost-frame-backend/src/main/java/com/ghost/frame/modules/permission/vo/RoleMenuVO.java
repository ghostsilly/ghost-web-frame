package com.ghost.frame.modules.permission.vo;

import com.ghost.frame.modules.permission.enums.PermissionRoleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema(description = "角色菜单VO")
@AllArgsConstructor
@NoArgsConstructor
public class RoleMenuVO {
    /**
     * 角色ID
     */
    @Schema(description = "角色ID")
    private Long id;
    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    private String name;
    /**
     * 角色编码
     */
    @Schema(description = "角色编码")
    private String code;
    /**
     * 角色状态
     */
    @Schema(description = "角色状态")
    private PermissionRoleStatus status;
    /**
     * 角色备注
     */
    @Schema(description = "角色备注")
    private String remark;
    /**
     * 绑定菜单列表
     */
    @Schema(description = "绑定菜单列表")
    private List<BindMenuVO> bindMenuVOList;
}
