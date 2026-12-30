package ds;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import model.Map;

/**
 * ds 目录下 7 个数据结构的测试，不依赖第三方库。
 * 运行方法见 README.md。
 */
public class DsTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("  [失败] " + name);
        }
    }

    public static void main(String[] args) {
        run("队列 MyQueue", DsTest::testQueue);
        run("栈 MyStack", DsTest::testStack);
        run("链表 MyLinkedList", DsTest::testLinkedList);
        run("二叉树 MyTree", DsTest::testTree);
        run("排序 MySort", DsTest::testSort);
        run("查找 MySearch", DsTest::testSearch);
        run("图 MyGraph", DsTest::testGraph);
        run("真实地图上的最短路径", DsTest::testGraphOnGameMap);
        System.out.println("通过 " + passed + " 项，失败 " + failed + " 项");
        if (failed > 0) System.exit(1);
    }

    private static void run(String name, Runnable test) {
        System.out.println(name);
        try {
            test.run();
        } catch (RuntimeException e) {
            check(name + " 抛出异常 " + e, false);
        }
    }

    private static void testQueue() {
        MyQueue q = new MyQueue();
        check("新队列为空", q.isEmpty());
        check("空队列出队返回null", q.poll() == null);
        q.offer("a");
        q.offer("b");
        check("入队后不为空", !q.isEmpty());
        check("先进先出", "a".equals(q.poll()) && "b".equals(q.poll()));
        check("取完后为空", q.isEmpty());
        q.offer("c"); // 取空后再入队，检查tail有没有正确重置
        check("取空后可以继续使用", "c".equals(q.poll()) && q.isEmpty());

        Random rnd = new Random(1);
        MyQueue mine = new MyQueue();
        ArrayDeque<Object> std = new ArrayDeque<>();
        boolean same = true;
        for (int i = 0; i < 2000; i++) {
            if (rnd.nextInt(5) < 3) {
                mine.offer(i);
                std.offer(i);
            } else {
                Object expect = std.poll();
                same &= expect == null ? mine.poll() == null : expect.equals(mine.poll());
            }
            same &= mine.isEmpty() == std.isEmpty();
        }
        check("2000次随机操作与Java标准队列一致", same);
    }

    private static void testStack() {
        MyStack s = new MyStack();
        check("新栈为空", s.isEmpty());
        check("空栈出栈返回null", s.pop() == null);
        s.push(new int[]{1, 1});
        s.push(new int[]{2, 3});
        check("入栈后不为空", !s.isEmpty());
        check("后进先出", Arrays.equals(s.pop(), new int[]{2, 3}) && Arrays.equals(s.pop(), new int[]{1, 1}));
        check("取完后为空", s.isEmpty() && s.pop() == null);
    }

    private static List<Object> toList(MyLinkedList list) {
        List<Object> out = new ArrayList<>();
        for (MyLinkedList.Node n = list.getHead(); n != null; n = n.next) out.add(n.value);
        return out;
    }

    private static void testLinkedList() {
        MyLinkedList list = new MyLinkedList();
        check("空链表头节点为null", list.getHead() == null && list.size() == 0);
        check("空链表删除返回false", !list.remove("x"));
        for (String v : new String[]{"a", "b", "c", "b", "d"}) list.add(v);
        check("按顺序添加到尾部", toList(list).equals(Arrays.asList("a", "b", "c", "b", "d")));
        check("删除中间节点，且只删第一个", list.remove("b") && toList(list).equals(Arrays.asList("a", "c", "b", "d")));
        check("删除头节点", list.remove("a") && toList(list).equals(Arrays.asList("c", "b", "d")));
        check("删除尾节点", list.remove("d") && toList(list).equals(Arrays.asList("c", "b")));
        list.add("e");
        check("删尾后还能继续添加", toList(list).equals(Arrays.asList("c", "b", "e")));
        check("删除不存在的值返回false", !list.remove("zzz") && list.size() == 3);
        list.remove("c");
        list.remove("b");
        list.remove("e");
        check("全部删除后为空", list.getHead() == null && list.size() == 0);
    }

    private static SkillTree.Skill skill(String name) {
        return new SkillTree.Skill(name, null, 1);
    }

    private static List<String> names(MyTree tree) {
        List<String> out = new ArrayList<>();
        for (SkillTree.Skill s : tree.traverse()) out.add(s.name);
        return out;
    }

    private static void testTree() {
        MyTree empty = new MyTree();
        check("空树", empty.getRoot() == null && empty.getDepth() == 0 && empty.getNodeCount() == 0
                && empty.getLeafCount() == 0 && empty.traverse().isEmpty());

        MyTree game = new SkillTree().getTree();
        check("技能树先序遍历与老师演示一致",
                names(game).equals(Arrays.asList("技能树根", "加速", "分数加成", "无敌", "穿墙")));
        check("技能树节点数5", game.getNodeCount() == 5);
        check("技能树深度3", game.getDepth() == 3);
        check("技能树叶子数2", game.getLeafCount() == 2);

        MyTree chain = new MyTree();
        for (String s : new String[]{"a", "b", "c", "d"}) chain.insert(skill(s));
        check("依次变大时退化成一条链", chain.getDepth() == 4 && chain.getLeafCount() == 1);
        chain.insert(skill("c"));
        check("重复插入不增加节点", chain.getNodeCount() == 4);
    }

    private static void testSort() {
        Random rnd = new Random(2);
        boolean ok = true;
        for (int round = 0; round < 500; round++) {
            int size = rnd.nextInt(30);
            int[] arr = new int[size + 5];
            for (int i = 0; i < arr.length; i++) arr[i] = rnd.nextInt(20) - 5;
            int[] expect = arr.clone();
            Arrays.sort(expect, 0, size);
            for (int i = 0, j = size - 1; i < j; i++, j--) {
                int t = expect[i];
                expect[i] = expect[j];
                expect[j] = t;
            }
            MySort.sort(arr, size);
            ok &= Arrays.equals(arr, expect); // 同时检查size之后的元素没有被改动
        }
        check("500组随机数组降序排序", ok);
    }

    private static void testSearch() {
        int[] arr = {90, 70, 50, 30, 10, 0, 0, 0};
        check("找得到首、中、尾", MySearch.contains(arr, 5, 90) && MySearch.contains(arr, 5, 50) && MySearch.contains(arr, 5, 10));
        check("不存在的值", !MySearch.contains(arr, 5, 60) && !MySearch.contains(arr, 5, 100) && !MySearch.contains(arr, 5, 5));
        check("不查找有效范围以外的0", !MySearch.contains(arr, 5, 0));
        check("空数组", !MySearch.contains(new int[0], 0, 1));

        Random rnd = new Random(3);
        boolean ok = true;
        for (int round = 0; round < 500; round++) {
            int size = rnd.nextInt(20);
            int[] a = new int[size];
            for (int i = 0; i < size; i++) a[i] = rnd.nextInt(30);
            MySort.sort(a, size);
            for (int v = -1; v <= 30; v++) {
                boolean expect = false;
                for (int x : a) expect |= x == v;
                ok &= MySearch.contains(a, size, v) == expect;
            }
        }
        check("500组随机数组与逐个查找结果一致", ok);
    }

    private static void testGraph() {
        MyGraph g = new MyGraph(7);
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {0, 4}, {4, 3}};
        for (int[] e : edges) g.addEdge(e[0], e[1]); // 5、6是孤立点
        check("选择更短的一条路", Arrays.asList(0, 4, 3).equals(g.bfs(0, 3)));
        check("起点等于终点", Arrays.asList(2).equals(g.bfs(2, 2)));
        check("不可达返回null", g.bfs(0, 6) == null);
    }

    /** 用另一种算法（Floyd）算出地图上任意两点的距离，与bfs的结果逐一对比。 */
    private static void testGraphOnGameMap() {
        Map map = new Map();
        int n = Map.ROWS * Map.COLS;
        int inf = 1000000;
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], inf);
            dist[i][i] = 0;
            for (int[] nb : map.getNeighbors(i / Map.COLS, i % Map.COLS)) {
                if (!map.isWall(i / Map.COLS, i % Map.COLS)) dist[i][nb[0] * Map.COLS + nb[1]] = 1;
            }
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (dist[i][k] + dist[k][j] < dist[i][j]) dist[i][j] = dist[i][k] + dist[k][j];

        boolean lengthOk = true;
        boolean stepsOk = true;
        for (int s = 0; s < n; s++) {
            for (int t = 0; t < n; t++) {
                List<Integer> path = map.getGraph().bfs(s, t);
                if (dist[s][t] >= inf) {
                    lengthOk &= path == null;
                    continue;
                }
                if (path == null || path.size() != dist[s][t] + 1) {
                    lengthOk = false;
                    continue;
                }
                stepsOk &= path.get(0) == s && path.get(path.size() - 1) == t;
                for (int i = 1; i < path.size(); i++) stepsOk &= dist[path.get(i - 1)][path.get(i)] == 1;
            }
        }
        check("任意两点的路径长度都是最短", lengthOk);
        check("路径首尾正确，每一步都相邻且不穿墙", stepsOk);
    }
}
