# 星际检索网络 · 贸易航线按钮

适用于 Starsector 0.98a-RC7 和原版 Stellar Networks 3.3.0，另需 LunaLib。

1. 如果你装过旧版整包补丁，先把 `stelnet` 恢复到原版 3.3.0。原版汉化包可一起启用。
2. 将 `StelnetRouteButtons` 文件夹放进游戏的 `mods`，在启动器启用 **Stellar Networks - Route Buttons**。
3. 在「交易中心 → 利润」点击买入或卖出市场旁的导航按钮，设置当前舰队的航线。买卖地点相同只显示一个按钮。

可在 LunaLib 的扩展设置中关闭 Route Buttons。面板太窄时继续显示原版表格，导航列会隐藏。

扩展在保存前恢复原版交易中心。版本 0.1.1 通过游戏公开的情报接口接入，修复 0.1.0 被游戏脚本加载器拦截后无按钮的问题。

源代码随包提供，按 GPL-3.0 发布。Stellar Networks 由 Jaghaimo 开发，贸易航线按钮由 abgtv 开发。

实测记录：在 Starsector 0.98a-RC8 和 Stellar Networks 3.3.0 下，0.1.1 可在原利润表分别导航至买入和卖出市场。启用附属 Mod 保存后，退出游戏、停用附属 Mod，测试档可正常读回。
