public class CO1_QuizClashAVL {
 
    static class Node {
        int score, height, size;
        Node left, right;
 
        Node(int score) {
            this.score = score;
            this.height = 1;
            this.size = 1;
        }
    }
 
    static int height(Node n) { return n == null ? 0 : n.height; }
    static int size(Node n)   { return n == null ? 0 : n.size; }
 
    static void update(Node n) {
        if (n != null) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
            n.size   = 1 + size(n.left) + size(n.right);
        }
    }
 
    static int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }
 
    static Node rotateRight(Node y) {
        Node x  = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left  = T2;
        update(y);
        update(x);
        System.out.println("  [Rotation] RR (Right) at pivot " + y.score);
        return x;
    }
 
    static Node rotateLeft(Node x) {
        Node y  = x.right;
        Node T2 = y.left;
        y.left  = x;
        x.right = T2;
        update(x);
        update(y);
        System.out.println("  [Rotation] LL (Left) at pivot " + x.score);
        return y;
    }
 
    static Node insert(Node node, int score) {
        if (node == null) return new Node(score);
 
        if (score < node.score)
            node.left  = insert(node.left, score);
        else if (score > node.score)
            node.right = insert(node.right, score);
        else
            return node; // duplicate
 
        update(node);
        int bf = balanceFactor(node);
 
        // LL
        if (bf > 1 && score < node.left.score)
            return rotateRight(node);
        // RR
        if (bf < -1 && score > node.right.score)
            return rotateLeft(node);
        // LR
        if (bf > 1 && score > node.left.score) {
            System.out.println("  [Rotation] LR at pivot " + node.score);
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // RL
        if (bf < -1 && score < node.right.score) {
            System.out.println("  [Rotation] RL at pivot " + node.score);
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }
 
    static Node minNode(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }
 
    static Node delete(Node node, int score) {
        if (node == null) return null;
 
        if (score < node.score)
            node.left  = delete(node.left, score);
        else if (score > node.score)
            node.right = delete(node.right, score);
        else {
            if (node.left == null || node.right == null)
                return (node.left != null) ? node.left : node.right;
            Node successor = minNode(node.right);
            node.score = successor.score;
            node.right = delete(node.right, successor.score);
        }
 
        update(node);
        int bf = balanceFactor(node);
 
        if (bf > 1 && balanceFactor(node.left) >= 0)  return rotateRight(node);
        if (bf > 1 && balanceFactor(node.left) < 0)  { node.left = rotateLeft(node.left);  return rotateRight(node); }
        if (bf < -1 && balanceFactor(node.right) <= 0) return rotateLeft(node);
        if (bf < -1 && balanceFactor(node.right) > 0) { node.right = rotateRight(node.right); return rotateLeft(node); }
        return node;
    }
 
    // Rank of a score (1 = highest)
    static int getRank(Node node, int score) {
        if (node == null) return -1;
        if (score == node.score)
            return size(node.right) + 1;
        else if (score > node.score)
            return getRank(node.right, score);
        else
            return size(node.right) + 1 + getRank(node.left, score);
    }
 
    // Top-K scores (descending)
    static void topK(Node node, int k, int[] count) {
        if (node == null || count[0] >= k) return;
        topK(node.right, k, count);
        if (count[0] < k) {
            System.out.print(node.score + (count[0] < k - 1 ? ", " : ""));
            count[0]++;
        }
        topK(node.left, k, count);
    }
 
    // Print tree structure (in-order with sizes)
    static void inorder(Node node) {
        if (node == null) return;
        inorder(node.left);
        System.out.printf("  score=%-5d height=%-3d size=%-3d bf=%d%n",
                node.score, node.height, node.size, balanceFactor(node));
        inorder(node.right);
    }
 
    public static void main(String[] args) {
        System.out.println("=== QuizClash Live Tournament Leaderboard — Rank-Augmented AVL Tree ===");
        System.out.println("60,000 active players | 10,000 score-updates/sec | 2,000 rank-queries/sec");
        System.out.println("Requirement: O(log n) for update and rank queries\n");
 
        int[] scores = {820, 540, 910, 770, 880, 460, 990, 600, 730, 950, 510};
        Node root = null;
 
        System.out.println("--- Inserting 11 scores in arrival order ---");
        for (int s : scores) {
            System.out.println("Inserting: " + s);
            root = insert(root, s);
        }
 
        System.out.println("\n--- Initial AVL Tree (in-order, ascending) ---");
        inorder(root);
        System.out.println("Root = " + root.score + "  | Total nodes (size) = " + root.size);
 
        System.out.println("\n--- Rank Queries on Initial Tree ---");
        int[] queryScores = {990, 950, 820, 510};
        for (int s : queryScores) {
            System.out.println("Rank of player with score " + s + " = " + getRank(root, s));
        }
 
        System.out.println("\n--- Top 5 Players (Initial Tree) ---");
        System.out.print("Top 5 scores: ");
        topK(root, 5, new int[]{0});
        System.out.println();
 
        // Update 1: 540 → 815
        System.out.println("\n--- Update 1: Player score 540 jumps to 815 ---");
        System.out.println("Step 1: Delete 540");
        root = delete(root, 540);
        System.out.println("Step 2: Insert 815");
        root = insert(root, 815);
        System.out.println("Tree after Update 1:");
        inorder(root);
 
        // Update 2: 910 → 685
        System.out.println("\n--- Update 2: Player score 910 drops to 685 ---");
        System.out.println("Step 1: Delete 910");
        root = delete(root, 910);
        System.out.println("Step 2: Insert 685");
        root = insert(root, 685);
        System.out.println("Tree after Update 2:");
        inorder(root);
 
        System.out.println("\n--- Rank Queries on Final Tree ---");
        int[] finalQueries = {990, 950, 820, 685};
        for (int s : finalQueries) {
            System.out.println("Rank of player with score " + s + " = " + getRank(root, s));
        }
 
        System.out.println("\n--- Top 5 Players (Final Tree) ---");
        System.out.print("Top 5 scores: ");
        topK(root, 5, new int[]{0});
        System.out.println();
 
        System.out.println("\n=== Time Complexity ===");
        System.out.println("Insert / Delete : O(log n)");
        System.out.println("Rank Query      : O(log n)  [using subtree size]");
        System.out.println("Top-K Query     : O(log n + K)");
        System.out.println("Naive scan over 60,000 players = O(n) — too slow");
        System.out.println("\nProcess finished with exit code 0");
    }
}