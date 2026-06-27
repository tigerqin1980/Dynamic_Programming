/**
 * 运筹学——动态规划
 * 问题5：机器更换问题（Machine Replacement Problem）
 *
 * 【问题描述】
 *   汽车修理店需要在未来 5 年内维持一台发动机分析仪正常运转。
 *   购买新机器费用：$1000。
 *   机器最多使用 3 年，第 k 年的维护成本为 mk，以旧换新残值为 sk。
 *   目标：制定最优更换策略，最小化 5 年内的净总成本。
 *   净总成本 = 购置成本 + 维护成本 - 残值收入
 *
 * 【DP 建模（方法二：替代DP）】
 *   阶段 t    ：时刻 t（t = 0,1,...,5），表示"在时刻 t 购入新机器"
 *   状态      ：在时刻 t 必然持有一台新机器（唯一状态，无需显式编码）
 *   决策 y    ：将该机器使用至时刻 y 再换新（t+1 ≤ y ≤ t+3，且 y ≤ 5）
 *   递推方程  ：g[t] = min{ c[t][y] + g[y] }
 *              c[t][y] = 1000 + m1 + ... + m(y-t) - s(y-t)
 *   终止条件  ：g[5] = 0（第5年结束，无需再购机）
 */
class MachineReplacement {

    // -----------------------------------------------------------------------
    // 问题参数
    // -----------------------------------------------------------------------

    /** 规划年限（共 5 年） */
    static final int YEARS = 5;

    /** 新机器购置成本（美元） */
    static final int BUY_COST = 1000;

    /**
     * 第 k 年的维护成本（k=1,2,3）。
     * maint[0]=m1=60，maint[1]=m2=80，maint[2]=m3=120。
     * 数据来源：PPT 原题。
     */
    static final int[] maint = { 60, 80, 120 };

    /**
     * 使用 k 年后以旧换新的残值（k=1,2,3）。
     * salvage[0]=s1=800，salvage[1]=s2=600，salvage[2]=s3=500。
     * 数据来源：PPT 原题。
     */
    static final int[] salvage = { 800, 600, 500 };

    // -----------------------------------------------------------------------
    // DP 表
    // -----------------------------------------------------------------------

    /**
     * g[t]：在时刻 t 购入新机器，从时刻 t 到时刻 5 的最小净总成本。
     * g[5] = 0 为终止条件。
     */
    static double[] g = new double[YEARS + 1];

    /**
     * bestY[t]：在时刻 t 购入新机器后，最优的换机时刻 y。
     * 用于回溯还原完整更换计划。
     */
    static int[] bestY = new int[YEARS + 1];

    // -----------------------------------------------------------------------
    // 主方法
    // -----------------------------------------------------------------------
    public static void main(String[] args) {
        printHeader();
        step1_setTerminalCondition();
        step2_backwardInduction();
        step3_printOptimalValue();
        step4_backtrack();
    }

    // -----------------------------------------------------------------------
    // 辅助：生成分隔线（兼容 Java 8，不使用 String.repeat）
    // -----------------------------------------------------------------------
    static String dashes(int n) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < n; k++) sb.append('-');
        return sb.toString();
    }

    // -----------------------------------------------------------------------
    // 辅助：计算 c[t][y]
    // -----------------------------------------------------------------------
    /**
     * 计算在时刻 t 购入新机器、使用至时刻 y 的净成本：
     *   c[t][y] = 购置费 + 各年维护费之和 - 以旧换新残值
     *           = 1000 + m1 + m2 + ... + m(y-t) - s(y-t)
     * 其中使用年数 = y - t（1 ≤ y-t ≤ 3）。
     */
    static int cost(int t, int y) {
        int years = y - t;          // 本台机器使用年数
        int c = BUY_COST;           // 购置成本
        for (int k = 1; k <= years; k++) {
            c += maint[k - 1];      // 累加各年维护费（maint 下标从 0 开始）
        }
        c -= salvage[years - 1];    // 减去以旧换新残值
        return c;
    }

    // -----------------------------------------------------------------------
    // 打印标题
    // -----------------------------------------------------------------------
    static void printHeader() {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   运筹学·动态规划 —— 机器更换问题 Machine Replacement     ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.printf("  规划年限：%d 年  |  新机购置：$%d%n", YEARS, BUY_COST);
        System.out.printf("  维护成本：m1=$%d, m2=$%d, m3=$%d%n",
                maint[0], maint[1], maint[2]);
        System.out.printf("  以旧换新残值：s1=$%d, s2=$%d, s3=$%d%n",
                salvage[0], salvage[1], salvage[2]);
        System.out.println();

        // 打印 c[t][y] 成本矩阵，便于核对
        System.out.println("  c[t][y] 成本矩阵（在时刻t购机、用至时刻y的净成本）：");
        System.out.printf("  %-6s", "t\\y");
        for (int y = 1; y <= YEARS; y++) System.out.printf("%8d", y);
        System.out.println();
        System.out.println("  " + dashes(46));
        for (int t = 0; t < YEARS; t++) {
            System.out.printf("  %-6d", t);
            for (int y = t + 1; y <= Math.min(t + 3, YEARS); y++) {
                System.out.printf("%8d", cost(t, y));
            }
            System.out.println();
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第一步：设置终止条件
    // -----------------------------------------------------------------------
    /**
     * g[5] = 0：第5年结束时无需再采购机器，净成本为 0。
     * 这是后向递推的"起始基准"。
     */
    static void step1_setTerminalCondition() {
        System.out.println("【第一步】设置终止条件：g[5] = 0（规划期结束，无需再购机）");
        g[YEARS] = 0.0;
        bestY[YEARS] = -1;
        System.out.printf("  g[%d] = %.1f%n%n", YEARS, g[YEARS]);
    }

    // -----------------------------------------------------------------------
    // 第二步：后向递推
    // -----------------------------------------------------------------------
    /**
     * 核心 DP 递推，从时刻 t=4 逐步回推到时刻 t=0。
     *
     * 对每个时刻 t，枚举决策 y（换机时刻）：
     *   - 合法范围  ：t+1 ≤ y ≤ min(t+3, 5)（最多用3年，不超过规划期）
     *   - 本段成本  = c[t][y]（购置+维护-残值）
     *   - 后续最优  = g[y]
     *   - 取最小值更新 g[t]，记录最优换机时刻 bestY[t]
     */
    static void step2_backwardInduction() {
        System.out.println("【第二步】后向递推（时刻 4 → 时刻 0）");
        System.out.printf("%n  %-6s %-8s %-12s %-10s %-10s%n",
                "时刻t", "最优y*", "c[t][y*]", "g[y*]", "g[t]");
        System.out.println("  " + dashes(50));

        for (int t = YEARS - 1; t >= 0; t--) {
            double minCost = Double.MAX_VALUE;
            int    optY    = -1;

            // 枚举换机时刻 y（最少用1年，最多用3年，且不超过规划期末）
            for (int y = t + 1; y <= Math.min(t + 3, YEARS); y++) {
                double total = cost(t, y) + g[y];
                if (total < minCost) {
                    minCost = total;
                    optY    = y;
                }
            }

            g[t]     = minCost;  // 存储时刻 t 的最优净总成本
            bestY[t] = optY;     // 存储最优换机时刻

            System.out.printf("  %-6d %-8d %-12d %-10.1f %-10.1f%n",
                    t, optY, cost(t, optY), g[optY], g[t]);
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第三步：输出最优总成本
    // -----------------------------------------------------------------------
    /**
     * g[0] 即为：从时刻0购入新机器、5年内的最小净总成本。
     */
    static void step3_printOptimalValue() {
        System.out.println("【第三步】最优净总成本");
        System.out.printf("  g[0] = %.2f 美元%n%n", g[0]);
    }

    // -----------------------------------------------------------------------
    // 第四步：回溯还原最优更换计划
    // -----------------------------------------------------------------------
    /**
     * 从时刻 t=0 出发，沿 bestY 数组逐步追踪换机时刻，直到到达时刻5。
     *   - 在时刻 t 购入新机器，使用至时刻 y*，净成本 c[t][y*]
     *   - 时刻 y* 再次购入新机器，继续递推
     */
    static void step4_backtrack() {
        System.out.println("【第四步】回溯还原最优机器更换计划");
        System.out.printf("  %-10s %-10s %-12s %-12s%n",
                "购机时刻", "换机时刻", "使用年数", "本段净成本($)");
        System.out.println("  " + dashes(48));

        int    t     = 0;     // 当前购机时刻（从时刻0开始）
        double total = 0.0;   // 累计净总成本

        while (t < YEARS) {
            int y      = bestY[t];       // 最优换机时刻
            int c      = cost(t, y);     // 本段净成本
            int useYrs = y - t;          // 本台机器使用年数
            total += c;
            System.out.printf("  时刻 %-5d 时刻 %-5d %-12d %-12d%n",
                    t, y, useYrs, c);
            t = y;  // 下一台机器在时刻 y 购入
        }

        System.out.println("  " + dashes(48));
        System.out.printf("  5年净总成本 = %.2f 美元%n", total);
        System.out.println("===========================================================");
    }
}