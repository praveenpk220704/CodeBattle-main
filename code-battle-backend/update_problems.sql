-- Problem 1: Two Sum (DSA, EASY)
UPDATE problems SET
  title = 'Two Sum',
  description = 'Given an array of integers nums and an integer target, return the indices of the two numbers such that they add up to target. You may assume that each input has exactly one solution, and you may not use the same element twice. Return the two indices in ascending order.',
  difficulty = 'EASY',
  topic = 'DSA',
  input_format = 'First line: integer N (size of array). Second line: N space-separated integers. Third line: target integer.',
  output_format = 'Print two space-separated 0-based indices whose elements sum to target.',
  sample_input = E'4\n2 7 11 15\n9',
  sample_output = '0 1',
  constraints = '2 <= N <= 10000 | -10^9 <= nums[i] <= 10^9 | Exactly one valid answer exists.',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        int target = sc.nextInt();\n        // Write your solution here\n        // Print two indices separated by space\n    }\n}',
  test_cases_json = E'[{"input":"4\\n2 7 11 15\\n9","output":"0 1","hidden":false},{"input":"3\\n3 2 4\\n6","output":"1 2","hidden":true},{"input":"2\\n3 3\\n6","output":"0 1","hidden":true}]',
  expected_output = '0 1'
WHERE id = 1;

-- Problem 2: Palindrome Check (DSA, EASY)
UPDATE problems SET
  title = 'Palindrome Number',
  description = 'Given an integer x, return true if x is a palindrome, and false otherwise. An integer is a palindrome when it reads the same forward and backward. For example, 121 is a palindrome while 123 is not. Negative numbers are NOT palindromes. Print "true" or "false".',
  difficulty = 'EASY',
  topic = 'DSA',
  input_format = 'A single integer x.',
  output_format = 'Print "true" if x is a palindrome, otherwise print "false".',
  sample_input = '121',
  sample_output = 'true',
  constraints = '-2^31 <= x <= 2^31 - 1',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int x = sc.nextInt();\n        // Write your solution here\n        // Print true or false\n    }\n}',
  test_cases_json = E'[{"input":"121","output":"true","hidden":false},{"input":"-121","output":"false","hidden":true},{"input":"10","output":"false","hidden":true},{"input":"0","output":"true","hidden":true}]',
  expected_output = 'true'
WHERE id = 2;

-- Problem 3: Reverse a Linked List (DSA, MEDIUM)
UPDATE problems SET
  title = 'Reverse Array',
  description = 'Given an array of N integers, reverse the array in-place and print the reversed array. Do NOT use any extra array. You must reverse the array using only O(1) extra space.',
  difficulty = 'MEDIUM',
  topic = 'DSA',
  input_format = 'First line: integer N (size of array). Second line: N space-separated integers.',
  output_format = 'Print the reversed array as N space-separated integers on a single line.',
  sample_input = E'5\n1 2 3 4 5',
  sample_output = '5 4 3 2 1',
  constraints = '1 <= N <= 100000 | -10^9 <= arr[i] <= 10^9',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] arr = new int[n];\n        for (int i = 0; i < n; i++) arr[i] = sc.nextInt();\n        // Reverse the array in-place\n        // Print the reversed array\n    }\n}',
  test_cases_json = E'[{"input":"5\\n1 2 3 4 5","output":"5 4 3 2 1","hidden":false},{"input":"1\\n42","output":"42","hidden":true},{"input":"4\\n10 20 30 40","output":"40 30 20 10","hidden":true}]',
  expected_output = '5 4 3 2 1'
WHERE id = 3;

-- Problem 4: Maximum Subarray (DSA, HARD)
UPDATE problems SET
  title = 'Maximum Subarray Sum',
  description = 'Given an integer array nums, find the subarray with the largest sum, and return its sum. A subarray is a contiguous non-empty sequence of elements within an array. Use Kadane''s Algorithm for an O(n) solution. If all numbers are negative, return the largest single element.',
  difficulty = 'HARD',
  topic = 'DSA',
  input_format = 'First line: integer N (size of array). Second line: N space-separated integers (can be negative).',
  output_format = 'Print a single integer representing the maximum subarray sum.',
  sample_input = E'9\n-2 1 -3 4 -1 2 1 -5 4',
  sample_output = '6',
  constraints = '1 <= N <= 100000 | -10^4 <= nums[i] <= 10^4',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        // Apply Kadane''s Algorithm\n        // Print maximum subarray sum\n    }\n}',
  test_cases_json = E'[{"input":"9\\n-2 1 -3 4 -1 2 1 -5 4","output":"6","hidden":false},{"input":"1\\n1","output":"1","hidden":true},{"input":"5\\n5 4 -1 7 8","output":"23","hidden":true},{"input":"3\\n-3 -2 -1","output":"-1","hidden":true}]',
  expected_output = '6'
WHERE id = 4;
