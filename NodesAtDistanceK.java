// Question 1: Print all nodes that are exactly K levels below the root
// Method: Recursion - we count down from K as we go deeper in the tree

public class NodesAtDistanceK {

    // ---- Node class (given in assignment) ----
    static class Node {
        int data;
        Node left;
        Node right;

        Node(int data) {
            this.data = data;
            this.left  = null;
            this.right = null;
        }
    }

    // ---- Main recursive method ----
    // How it works:
    //   - We start at root with distLeft = K
    //   - Every time we go one level deeper, we reduce distLeft by 1
    //   - When distLeft becomes 0, we are exactly K levels away -> print the node
    //   - If we hit a null (empty spot), we stop
    static void printNodesAtDistance(Node node, int distLeft) {

        // Stop if there is no node here
        if (node == null) {
            return;
        }

        // We reached exactly K levels deep -> print this node's value
        if (distLeft == 0) {
            System.out.print(node.data + " ");
            return;
        }

        // Go deeper into left child, one level closer to target
        printNodesAtDistance(node.left,  distLeft - 1);

        // Go deeper into right child, one level closer to target
        printNodesAtDistance(node.right, distLeft - 1);
    }

    public static void main(String[] args) {

        // Build this tree:
        //
        //          1          <- level 0 (root)
        //        /   \
        //       2     3       <- level 1
        //      / \   / \
        //     4   5 6   7     <- level 2

        Node root        = new Node(1);
        root.left        = new Node(2);
        root.right       = new Node(3);
        root.left.left   = new Node(4);
        root.left.right  = new Node(5);
        root.right.left  = new Node(6);
        root.right.right = new Node(7);

        // Test for K = 0, 1, 2, 3
        for (int k = 0; k <= 3; k++) {
            System.out.print("Nodes at distance " + k + ": ");
            printNodesAtDistance(root, k);
            System.out.println();
        }
    }
}

/* Output
Nodes at distance 0: 1
Nodes at distance 1: 2 3
Nodes at distance 2: 4 5 6 7
Nodes at distance 3:
 */
