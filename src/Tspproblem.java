/**
 * 运筹学——动态规划
 * 问题6：旅行商问题（Traveling Salesman Problem, TSP）
 *
 * 【问题描述】
 *   竞选人 Walter 从纽约出发，需依次访问迈阿密、达拉斯、芝加哥，
 *   最后返回纽约总部，求总里程最短的访问顺序。
 *   城市编号：1=纽约, 2=迈阿密, 3=达拉斯, 4=芝加哥
 *
 * 【DP 建模】
 *   阶段 t    ：已访问城市数（t = 0 → n-1）
 *   状态 (i,S)：当前所在城市 i，已访问城市集合 S（用位掩码表示）
 *   决策 j    ：下一步访问城市 j（j ∉ S，j ≠ 1）
 *   递推方程  ：F[t](i,S) = min{ dist[i][j] + F[t+1](j, S∪{j}) }
 *   终止条件  ：F[n](i, {2,3,4}) = dist[i][1]（从当前城市直接返回纽约）
 *
 * 【位掩码说明】
 *   城市 2,3,4 分别对应位 0,1,2（即 1<<0, 1<<1, 1<<2）
 *   全集 = 0b111 = 7，表示城市 2,3,4 均已访问
 */
class TSPProblem {

    // -----------------------------------------------------------------------
    // 问题参数
    // -----------------------------------------------------------------------

    /** 城市总数（包含出发城市纽约） */
    static final int N = 4;

    /** 城市名称（下标 0~3 对应城市 1~4） */
    static final String[] cityName = { "纽约", "迈阿密", "达拉斯", "芝加哥" };

    /**
     * 城市间距离表 dist[i][j]（英里，下标 0~3 对应城市 1~4）。
     * 数据来源：PPT 原题。
     */
    static final int[][] dist = {
            //  纽约   迈阿密  达拉斯  芝加哥
            {   0,   1300,  1500,   700 },  // 纽约
            { 1300,     0,  1200,  1400 },  // 迈阿密
            { 1500,  1200,     0,   900 },  // 达拉斯
            {  700,  1400,   900,     0 },  // 芝加哥
    };

    /**
     * DP 表：dp[i][mask]
     *   i    ：当前所在城市下标（1~3，即迈阿密/达拉斯/芝加哥）
     *   mask ：已访问城市的位掩码（城市2→位0，城市3→位1，城市4→位2）
     *   值   ：从城市 i、已访问 mask 所表示城市的状态下，完成剩余行程返回纽约的最短距离
     */
    static int[][] dp     = new int[N][1 << (N - 1)];
    static int[][] dpNext = new int[N][1 << (N - 1)];  // 记录最优下一步城市，用于回溯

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
    // 辅助：将位掩码转换为城市集合字符串（便于打印）
    // -----------------------------------------------------------------------
    static String maskToStr(int mask) {
        StringBuilder sb = new StringBuilder("{");
        for (int b = 0; b < N - 1; b++) {
            if ((mask & (1 << b)) != 0) {
                if (sb.length() > 1) sb.append(",");
                sb.append(cityName[b + 1]);  // 位b对应城市下标 b+1
            }
        }
        sb.append("}");
        return sb.toString();
    }

    // -----------------------------------------------------------------------
    // 辅助：城市下标转位掩码中的位编号（城市下标1→位0，下标2→位1，下标3→位2）
    // -----------------------------------------------------------------------
    static int cityToBit(int cityIdx) {
        return cityIdx - 1;  // 城市下标 1~3 → 位 0~2
    }

    // -----------------------------------------------------------------------
    // 打印标题
    // -----------------------------------------------------------------------
    static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║    运筹学·动态规划 —— 旅行商问题 TSP Problem             ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println("  出发/返回：纽约(1)");
        System.out.println("  必访城市：迈阿密(2)、达拉斯(3)、芝加哥(4)");
        System.out.println("  目标：求访问顺序，使总里程最短。");
        System.out.println();
        System.out.println("  城市间距离（英里）：");
        System.out.printf("  %-10s", "");
        for (String s : cityName) System.out.printf("%-10s", s);
        System.out.println();
        System.out.println("  " + dashes(50));
        for (int i = 0; i < N; i++) {
            System.out.printf("  %-10s", cityName[i]);
            for (int j = 0; j < N; j++) System.out.printf("%-10d", dist[i][j]);
            System.out.println();
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第一步：设置终止条件
    // -----------------------------------------------------------------------
    /**
     * 终止条件：当三个城市（迈阿密、达拉斯、芝加哥）全部访问完毕后（mask = 0b111 = 7），
     * 只需从当前城市 i 直接返回纽约（城市下标0）：
     *   dp[i][7] = dist[i][0]
     */
    static void step1_setTerminalCondition() {
        int fullMask = (1 << (N - 1)) - 1;  // 全集掩码 = 0b111 = 7
        System.out.println("【第一步】设置终止条件（三城市全部访问后直接返回纽约）");
        System.out.printf("  全集掩码 = %d（二进制 %s，表示迈阿密、达拉斯、芝加哥均已访问）%n",
                fullMask, Integer.toBinaryString(fullMask));

        // 初始化所有状态为无穷大
        for (int i = 0; i < N; i++) {
            for (int mask = 0; mask < (1 << (N - 1)); mask++) {
                dp[i][mask]     = Integer.MAX_VALUE / 2;
                dpNext[i][mask] = -1;
            }
        }

        // 设置终止状态：从城市 i 已访完所有城市，直接返回纽约
        System.out.printf("  %-12s %-12s %-12s%n", "当前城市", "mask", "dp（返回纽约）");
        System.out.println("  " + dashes(38));
        for (int i = 1; i < N; i++) {  // i=1,2,3 对应迈阿密、达拉斯、芝加哥
            dp[i][fullMask]     = dist[i][0];   // 直接返回纽约的距离
            dpNext[i][fullMask] = 0;             // 下一步是纽约（下标0）
            System.out.printf("  %-12s %-12d %-12d%n",
                    cityName[i] + "(" + (i + 1) + ")", fullMask, dp[i][fullMask]);
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第二步：后向递推
    // -----------------------------------------------------------------------
    /**
     * 按已访问城市数从多到少递推（等价于按 mask 中1的个数从多到少）。
     *
     * 对每个状态 (i, mask)：
     *   - i    ：当前所在城市（1~3）
     *   - mask ：已访问城市集合（位掩码），且 i 本身必须在 mask 中
     *   - 枚举下一步城市 j（j ∉ mask，j ≠ 0，即未访问的非纽约城市）
     *   - dp[i][mask] = min{ dist[i][j] + dp[j][mask | (1<<cityToBit(j))] }
     */
    static void step2_backwardInduction() {
        System.out.println("【第二步】后向递推（按已访问城市数从多到少）");

        int fullMask = (1 << (N - 1)) - 1;

        // 按 mask 中 1 的个数从 N-2 递减到 0（终止条件已处理 N-1=3 个1的情况）
        for (int bits = N - 2; bits >= 0; bits--) {
            System.out.printf("%n  -- 已访问 %d 个城市的所有状态 --%n", bits);
            System.out.printf("  %-14s %-8s %-14s %-12s %-14s %-10s%n",
                    "当前城市i", "mask", "已访问集合", "下一城市j*", "dist[i][j*]", "dp[i][mask]");
            System.out.println("  " + dashes(72));

            // 枚举所有恰好有 bits 个1的掩码
            for (int mask = 0; mask <= fullMask; mask++) {
                if (Integer.bitCount(mask) != bits) continue;

                // 枚举当前城市 i（必须已在 mask 中，或 bits=0 时从任意未访城市出发）
                for (int i = 1; i < N; i++) {
                    // 当已访问城市数>0时，城市 i 必须已在 mask 中（当前是从 i 出发的）
                    if (bits > 0 && (mask & (1 << cityToBit(i))) == 0) continue;
                    // 当已访问城市数=0时，i 本身就是第一个被访问的城市，mask应为仅含i的掩码
                    if (bits == 0 && mask != 0) continue;

                    int    minDist = Integer.MAX_VALUE / 2;
                    int    optJ    = -1;
                    int    newMask = (bits == 0) ? (1 << cityToBit(i)) : mask;

                    // 枚举下一步城市 j（未访问、非纽约）
                    for (int j = 1; j < N; j++) {
                        if ((newMask & (1 << cityToBit(j))) != 0) continue;  // j 已访问，跳过
                        int nextMask = newMask | (1 << cityToBit(j));
                        if (dp[j][nextMask] == Integer.MAX_VALUE / 2) continue;
                        int total = dist[i][j] + dp[j][nextMask];
                        if (total < minDist) {
                            minDist = total;
                            optJ    = j;
                        }
                    }

                    if (optJ != -1) {
                        dp[i][newMask]     = minDist;
                        dpNext[i][newMask] = optJ;
                        System.out.printf("  %-14s %-8s %-14s %-12s %-14d %-10d%n",
                                cityName[i] + "(" + (i + 1) + ")",
                                newMask,
                                maskToStr(newMask),
                                cityName[optJ] + "(" + (optJ + 1) + ")",
                                dist[i][optJ],
                                dp[i][newMask]);
                    }
                }
            }
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第三步：输出最优总里程
    // -----------------------------------------------------------------------
    /**
     * 从纽约（下标0）出发，枚举第一步访问的城市 j，
     * 最优总里程 = min{ dist[0][j] + dp[j][1<<cityToBit(j)] }。
     */
    static void step3_printOptimalValue() {
        System.out.println("【第三步】从纽约出发的最优总里程");
        System.out.printf("  %-14s %-14s %-14s %-14s%n",
                "第一站j", "dist[纽约][j]", "dp[j][{j}]", "总里程");
        System.out.println("  " + dashes(58));

        int minTotal = Integer.MAX_VALUE / 2;
        int optFirst = -1;

        for (int j = 1; j < N; j++) {
            int maskJ = 1 << cityToBit(j);
            if (dp[j][maskJ] == Integer.MAX_VALUE / 2) continue;
            int total = dist[0][j] + dp[j][maskJ];
            System.out.printf("  %-14s %-14d %-14d %-14d%n",
                    cityName[j] + "(" + (j + 1) + ")",
                    dist[0][j], dp[j][maskJ], total);
            if (total < minTotal) {
                minTotal = total;
                optFirst = j;
            }
        }

        System.out.println("  " + dashes(58));
        System.out.printf("  最优总里程 = %d 英里（第一站：%s）%n%n",
                minTotal, cityName[optFirst]);
    }

    // -----------------------------------------------------------------------
    // 第四步：回溯还原最优路线
    // -----------------------------------------------------------------------
    /**
     * 从纽约（下标0）出发，选择最优第一站 optFirst，
     * 然后沿 dpNext 数组追踪，直到返回纽约。
     */
    static void step4_backtrack() {
        System.out.println("【第四步】回溯还原最优访问路线");

        // 找最优第一站
        int minTotal = Integer.MAX_VALUE / 2;
        int optFirst = -1;
        for (int j = 1; j < N; j++) {
            int maskJ = 1 << cityToBit(j);
            if (dp[j][maskJ] == Integer.MAX_VALUE / 2) continue;
            int total = dist[0][j] + dp[j][maskJ];
            if (total < minTotal) { minTotal = total; optFirst = j; }
        }

        System.out.printf("  %-8s %-14s %-14s %-12s%n",
                "步骤", "出发城市", "到达城市", "里程(英里)");
        System.out.println("  " + dashes(50));

        int    cur    = 0;                            // 当前城市（纽约出发）
        int    mask   = 0;                            // 已访问集合（初始为空）
        int    next   = optFirst;                     // 第一步去最优第一站
        int    step   = 1;
        int    total  = 0;

        // 先走第一步（纽约 → 第一站）
        System.out.printf("  第%d步    %-14s %-14s %-12d%n",
                step++,
                cityName[cur] + "(" + (cur + 1) + ")",
                cityName[next] + "(" + (next + 1) + ")",
                dist[cur][next]);
        total += dist[cur][next];
        cur    = next;
        mask   = 1 << cityToBit(cur);

        // 继续按 dpNext 追踪，直到返回纽约（下标0）
        while (cur != 0) {
            next = dpNext[cur][mask];
            if (next == -1) break;
            System.out.printf("  第%d步    %-14s %-14s %-12d%n",
                    step++,
                    cityName[cur] + "(" + (cur + 1) + ")",
                    cityName[next] + "(" + (next + 1) + ")",
                    dist[cur][next]);
            total += dist[cur][next];
            if (next != 0) mask |= (1 << cityToBit(next));
            cur = next;
        }

        System.out.println("  " + dashes(50));
        System.out.printf("  最优总里程 = %d 英里%n", total);
        System.out.println("==========================================================");
    }
}