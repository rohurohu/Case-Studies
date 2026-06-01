public class CO2_UberSurgeSegmentTree {

    static double[] tree;   // max values
    static double[] lazy;   // pending adds
    static int n = 16;

    static void build(int node, int start, int end) {
        lazy[node] = 0;
        if (start == end) {
            tree[node] = 1.0;
        } else {
            int mid = (start + end) / 2;
            build(2 * node, start, mid);
            build(2 * node + 1, mid + 1, end);
            tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
        }
    }

    static void pushDown(int node) {
        if (lazy[node] != 0) {
            tree[2 * node]     += lazy[node];
            lazy[2 * node]     += lazy[node];
            tree[2 * node + 1] += lazy[node];
            lazy[2 * node + 1] += lazy[node];
            lazy[node] = 0;
        }
    }

    static void update(int node, int start, int end, int l, int r, double val) {
        if (r < start || end < l) return;
        if (l <= start && end <= r) {
            tree[node] += val;
            lazy[node] += val;
            return;
        }
        pushDown(node);
        int mid = (start + end) / 2;
        update(2 * node, start, mid, l, r, val);
        update(2 * node + 1, mid + 1, end, l, r, val);
        tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
    }

    static double query(int node, int start, int end, int l, int r) {
        if (r < start || end < l) return 0;
        if (l <= start && end <= r) return tree[node];
        pushDown(node);
        int mid = (start + end) / 2;
        double left  = query(2 * node, start, mid, l, r);
        double right = query(2 * node + 1, mid + 1, end, l, r);
        return Math.max(left, right);
    }

    static void printLeaves() {
        System.out.print("Zone values: ");
        for (int i = 0; i < n; i++) {
            double val = query(1, 0, n - 1, i, i);
            System.out.printf("z%d=%.1f  ", i, val);
        }
        System.out.println();
    }

    public static void main(String[] args) {
        tree = new double[4 * n];
        lazy = new double[4 * n];

        System.out.println("=== Uber Bengaluru Surge Multiplier - Lazy Segment Tree ===");
        System.out.println("n = 16 geofenced zones (z0 to z15), all initialised to 1.0\n");

        build(1, 0, n - 1);
        System.out.print("Initial state -> ");
        printLeaves();

        // Operation 1
        System.out.println("\nOperation 1: update [3, 9] += 0.5  (MG Road event ends)");
        update(1, 0, n - 1, 3, 9, 0.5);
        System.out.print("After update  -> ");
        printLeaves();

        // Operation 2
        System.out.println("\nOperation 2: update [7, 14] += 0.3  (Whitefield IT shift ends)");
        update(1, 0, n - 1, 7, 14, 0.3);
        System.out.print("After update  -> ");
        printLeaves();

        // Operation 3
        System.out.println("\nOperation 3: query max [0, 15]");
        double result1 = query(1, 0, n - 1, 0, 15);
        System.out.printf("Max multiplier in zones [0, 15] = %.1f%n", result1);

        // Operation 4
        System.out.println("\nOperation 4: update [2, 6] += 0.7  (Cricket stadium emptying)");
        update(1, 0, n - 1, 2, 6, 0.7);
        System.out.print("After update  -> ");
        printLeaves();

        // Operation 5
        System.out.println("\nOperation 5: query max [4, 10]");
        double result2 = query(1, 0, n - 1, 4, 10);
        System.out.printf("Max multiplier in zones [4, 10] = %.1f%n", result2);

        System.out.println("\n=== Final Zone Multiplier Summary ===");
        printLeaves();
        System.out.println("\nTime Complexity: Update = O(log n)  |  Query = O(log n)");
        System.out.println("Space Complexity: O(n) tree + O(n) lazy array");
    }
}