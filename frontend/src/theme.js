/**
 * 站点统一主题色：深青色 (Tailwind teal-600)。
 * naive-ui 组件与 Tailwind primary 色板共用该值，保证全局一致。
 */
export const themeColors = {
  primary: '#0d9488',       // 主色 teal-600
  primaryHover: '#14b8a6',  // hover teal-500
  primaryPressed: '#0f766e',// 按下 teal-700
  primaryLight: '#5eead4',  // 浅色辅助 teal-300
}

/** naive-ui 全局主题覆盖 */
export const naiveThemeOverrides = {
  common: {
    primaryColor: themeColors.primary,
    primaryColorHover: themeColors.primaryHover,
    primaryColorPressed: themeColors.primaryPressed,
    primaryColorSuppl: themeColors.primary,
  },
}
