package com.ghost.frame.modules.menu.controller;

import com.ghost.frame.modules.common.controller.BaseController;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.entity.Response;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 菜单控制器。
 *
 * @author 34592
 */
@RestController
@RequestMapping("${api}/menu")
@Tag(name = "菜单管理", description = "菜单")
@RequiredArgsConstructor
public class MenuController extends BaseController {
  
  private final MenuService menuService;
  
  /**
   * 分页查询菜单。
   *
   * @param pageNum 页码
   * @param pageSize 每页大小
   * @param menuName 菜单名称
   * @return 菜单分页结果
   */
  @GetMapping("/page")
  @Operation(summary = "分页查询菜单")
  public Response<PageResult<Menu>> pageMenu(
      @RequestParam(defaultValue = "1") @Schema(description = "页码") Long pageNum,
      @RequestParam(defaultValue = "10") @Schema(description = "每页大小") Long pageSize,
      @Schema(description = "菜单名称") String menuName
  ){
    return Response.success(menuService.pageMenu(pageNum, pageSize, menuName));
  }
  
  @PostMapping("/save")
  @Operation(summary = "添加菜单")
  public Response<String> saveMenu(@RequestBody Menu menu){
    menuService.saveMenu(menu);
    return Response.success("添加菜单成功");
  }
  
}
