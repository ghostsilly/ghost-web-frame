package com.ghost.frame.modules.menu.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 菜单类型。
 *
 * @author 34592
 */
@Getter
@Schema(description = "菜单类型。JSON 为枚举名。DIR 目录，PAGE 页面，BUTTON 按钮")
public enum MenuType {
  DIR("DIR", "目录"),
  PAGE("PAGE", "页面"),
  BUTTON("BUTTON", "按钮");

  /**
   * 类型编码，与 menu.type 一致。
   */
  @EnumValue
  private final String code;

  /**
   * 类型描述。
   */
  private final String desc;

  MenuType(String code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}
