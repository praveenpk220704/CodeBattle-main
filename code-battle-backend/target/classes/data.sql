-- ============================================================
--  CodeBattle – Full Problem Seed (INSERT … ON CONFLICT)
--  Safe to re-run: existing rows are updated, not duplicated.
-- ============================================================

-- ── DSA – EASY ──────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (1, 'Two Sum',
  'Given an array of integers nums and an integer target, return the indices of the two numbers such that they add up to target. You may assume each input has exactly one solution. Return the two indices in ascending order.',
  'EASY', 'DSA', 'JAVA',
  'First line: integer N. Second line: N space-separated integers. Third line: target.',
  'Print two space-separated 0-based indices.',
  E'4\n2 7 11 15\n9', '0 1', '2 <= N <= 10000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        int target = sc.nextInt();\n        // Write your solution here\n    }\n}',
  E'[{"input":"4\\n2 7 11 15\\n9","output":"0 1","hidden":false},{"input":"3\\n3 2 4\\n6","output":"1 2","hidden":true}]',
  '0 1')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  input_format=EXCLUDED.input_format, output_format=EXCLUDED.output_format,
  sample_input=EXCLUDED.sample_input, sample_output=EXCLUDED.sample_output,
  constraints=EXCLUDED.constraints, starter_code=EXCLUDED.starter_code,
  test_cases_json=EXCLUDED.test_cases_json, expected_output=EXCLUDED.expected_output;

INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (2, 'Palindrome Number',
  'Given an integer x, print "true" if it is a palindrome, "false" otherwise. Negative numbers are NOT palindromes.',
  'EASY', 'DSA', 'JAVA',
  'A single integer x.',
  'Print "true" or "false".',
  '121', 'true', '-2^31 <= x <= 2^31-1',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int x = sc.nextInt();\n        // Write your solution here\n    }\n}',
  E'[{"input":"121","output":"true","hidden":false},{"input":"-121","output":"false","hidden":true},{"input":"10","output":"false","hidden":true}]',
  'true')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── DSA – MEDIUM ────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (3, 'Reverse Array',
  'Given an array of N integers, reverse it in-place and print the result.',
  'MEDIUM', 'DSA', 'JAVA',
  'First line: N. Second line: N space-separated integers.',
  'Print the reversed array.',
  E'5\n1 2 3 4 5', '5 4 3 2 1', '1 <= N <= 100000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] arr = new int[n];\n        for (int i = 0; i < n; i++) arr[i] = sc.nextInt();\n        // Reverse in-place and print\n    }\n}',
  E'[{"input":"5\\n1 2 3 4 5","output":"5 4 3 2 1","hidden":false},{"input":"1\\n42","output":"42","hidden":true}]',
  '5 4 3 2 1')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── DSA – HARD ──────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (4, 'Maximum Subarray Sum',
  'Find the subarray with the largest sum (Kadane''s Algorithm). If all numbers are negative, return the largest single element.',
  'HARD', 'DSA', 'JAVA',
  'First line: N. Second line: N space-separated integers (can be negative).',
  'Print the maximum subarray sum.',
  E'9\n-2 1 -3 4 -1 2 1 -5 4', '6', '1 <= N <= 100000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        // Kadane''s Algorithm\n    }\n}',
  E'[{"input":"9\\n-2 1 -3 4 -1 2 1 -5 4","output":"6","hidden":false},{"input":"3\\n-3 -2 -1","output":"-1","hidden":true}]',
  '6')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── PROBLEM_SOLVING – EASY ──────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (11, 'Fibonacci Number',
  'Given a number N (0-indexed), print the Nth Fibonacci number. F(0)=0, F(1)=1, F(n)=F(n-1)+F(n-2).',
  'EASY', 'PROBLEM_SOLVING', 'JAVA',
  'A single integer N.',
  'Print the Nth Fibonacci number.',
  '6', '8', '0 <= N <= 30',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Compute Fibonacci\n    }\n}',
  E'[{"input":"6","output":"8","hidden":false},{"input":"0","output":"0","hidden":true},{"input":"10","output":"55","hidden":true}]',
  '8')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (12, 'Count Vowels',
  'Given a string, count the number of vowels (a, e, i, o, u). The check is case-insensitive.',
  'EASY', 'PROBLEM_SOLVING', 'JAVA',
  'A single line containing a string.',
  'Print the count of vowels.',
  'Hello World', '3', '1 <= length <= 1000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String line = sc.nextLine();\n        // Count vowels\n    }\n}',
  E'[{"input":"Hello World","output":"3","hidden":false},{"input":"aeiou","output":"5","hidden":true},{"input":"rhythm","output":"0","hidden":true}]',
  '3')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── PROBLEM_SOLVING – MEDIUM ────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (13, 'Prime Number Check',
  'Given an integer N, print "Prime" if it is prime, "Not Prime" otherwise.',
  'MEDIUM', 'PROBLEM_SOLVING', 'JAVA',
  'A single integer N.',
  'Print "Prime" or "Not Prime".',
  '17', 'Prime', '1 <= N <= 10^6',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Check prime\n    }\n}',
  E'[{"input":"17","output":"Prime","hidden":false},{"input":"1","output":"Not Prime","hidden":true},{"input":"2","output":"Prime","hidden":true}]',
  'Prime')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (14, 'Anagram Check',
  'Given two strings, print "true" if they are anagrams, "false" otherwise. Ignore spaces and case.',
  'MEDIUM', 'PROBLEM_SOLVING', 'JAVA',
  'Two lines, each containing one string.',
  'Print "true" or "false".',
  E'listen\nsilent', 'true', '1 <= length <= 10000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s1 = sc.nextLine();\n        String s2 = sc.nextLine();\n        // Check anagram\n    }\n}',
  E'[{"input":"listen\\nsilent","output":"true","hidden":false},{"input":"hello\\nworld","output":"false","hidden":true}]',
  'true')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── PROBLEM_SOLVING – HARD ──────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (15, 'Longest Common Subsequence',
  'Given two strings, find the length of their Longest Common Subsequence (LCS).',
  'HARD', 'PROBLEM_SOLVING', 'JAVA',
  'Two lines, each with a string.',
  'Print the length of the LCS.',
  E'ABCBDAB\nBDCAB', '4', '1 <= length <= 1000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s1 = sc.nextLine();\n        String s2 = sc.nextLine();\n        // LCS with DP\n    }\n}',
  E'[{"input":"ABCBDAB\\nBDCAB","output":"4","hidden":false},{"input":"ABC\\nAC","output":"2","hidden":true}]',
  '4')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── SQL – EASY ──────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (21, 'Select All Employees',
  'Write a SQL query to retrieve all employees from the employees table ordered by id ascending. Schema: employees(id INT, name VARCHAR, department VARCHAR, salary INT)',
  'EASY', 'SQL', 'SQL',
  'Pre-created employees table. Write only the SELECT query.',
  'All columns ordered by id.',
  'SELECT * FROM employees ORDER BY id;',
  E'1,Alice,Engineering,90000\n2,Bob,Marketing,70000',
  'Table has at least 1 row.',
  'SELECT * FROM employees ORDER BY id;',
  '[]',
  E'1,Alice,Engineering,90000\n2,Bob,Marketing,70000')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (22, 'High Salary Employees',
  'Find all employees with salary > 80000. Return name and salary ordered by salary descending.',
  'EASY', 'SQL', 'SQL',
  'Pre-created employees table.',
  'name and salary for employees earning > 80000, ordered by salary DESC.',
  'SELECT name, salary FROM employees WHERE salary > 80000 ORDER BY salary DESC;',
  E'Alice,90000\nCharlie,85000',
  'Salary values are positive integers.',
  'SELECT name, salary FROM employees WHERE salary > 80000 ORDER BY salary DESC;',
  '[]',
  E'Alice,90000\nCharlie,85000')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── SQL – MEDIUM ────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (23, 'Department Average Salary',
  'Write a SQL query to find the average salary per department. Return department and avg_salary, ordered by avg_salary descending.',
  'MEDIUM', 'SQL', 'SQL',
  'Pre-created employees table.',
  'department and avg_salary ordered by avg_salary DESC.',
  'SELECT department, AVG(salary) as avg_salary FROM employees GROUP BY department ORDER BY avg_salary DESC;',
  'Engineering,87500',
  'Table has at least 1 department.',
  'SELECT department, AVG(salary) as avg_salary FROM employees GROUP BY department ORDER BY avg_salary DESC;',
  '[]',
  'Engineering,87500')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── SQL – HARD ──────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (24, 'Top N Salaries',
  'Find the top 3 distinct salary values from the employees table, ordered from highest to lowest.',
  'HARD', 'SQL', 'SQL',
  'Pre-created employees table.',
  'Top 3 distinct salaries ordered descending.',
  'SELECT DISTINCT salary FROM employees ORDER BY salary DESC LIMIT 3;',
  E'90000\n85000\n70000',
  'Table has at least 3 rows.',
  'SELECT DISTINCT salary FROM employees ORDER BY salary DESC LIMIT 3;',
  '[]',
  E'90000\n85000\n70000')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── JAVA – EASY ─────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (31, 'Sum of Array Elements',
  'Given N integers, compute and print their sum.',
  'EASY', 'JAVA', 'JAVA',
  'First line: N. Next N lines: one integer per line.',
  'Print the sum.',
  E'5\n1\n2\n3\n4\n5', '15', '1 <= N <= 1000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        long sum = 0;\n        for (int i = 0; i < n; i++) sum += sc.nextInt();\n        System.out.println(sum);\n    }\n}',
  E'[{"input":"5\\n1\\n2\\n3\\n4\\n5","output":"15","hidden":false},{"input":"1\\n42","output":"42","hidden":true}]',
  '15')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (32, 'Count Words in a String',
  'Given a sentence, count the number of words. Words are separated by one or more spaces.',
  'EASY', 'JAVA', 'JAVA',
  'A single line containing a sentence.',
  'Print the number of words.',
  'The quick brown fox', '4', '1 <= length <= 1000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String line = sc.nextLine().trim();\n        System.out.println(line.split("\\\\s+").length);\n    }\n}',
  E'[{"input":"The quick brown fox","output":"4","hidden":false},{"input":"hello","output":"1","hidden":true}]',
  '4')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── JAVA – MEDIUM ───────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (33, 'Stack using Queue',
  'Implement a stack using two queues. Read N operations: PUSH x or POP. For each POP print the popped value or -1 if empty.',
  'MEDIUM', 'JAVA', 'JAVA',
  'First line: N. Next N lines: PUSH x or POP.',
  'For each POP print the value or -1.',
  E'4\nPUSH 1\nPUSH 2\nPOP\nPOP',
  E'2\n1',
  '1 <= N <= 1000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt(); sc.nextLine();\n        Deque<Integer> stack = new ArrayDeque<>();\n        for (int i = 0; i < n; i++) {\n            String op = sc.nextLine().trim();\n            if (op.startsWith("PUSH")) {\n                stack.push(Integer.parseInt(op.split(" ")[1]));\n            } else {\n                System.out.println(stack.isEmpty() ? -1 : stack.pop());\n            }\n        }\n    }\n}',
  E'[{"input":"4\\nPUSH 1\\nPUSH 2\\nPOP\\nPOP","output":"2\\n1","hidden":false}]',
  E'2\n1')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── JAVA – HARD ─────────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (34, 'Word Frequency Counter',
  'Given N lines of text, count the frequency of each word (case-insensitive). Print each word and its count in alphabetical order.',
  'HARD', 'JAVA', 'JAVA',
  'First line: N. Next N lines: text.',
  'Each word and count in alphabetical order.',
  E'2\nhello world\nhello java',
  E'hello 2\njava 1\nworld 1',
  '1 <= N <= 1000',
  E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt(); sc.nextLine();\n        Map<String,Integer> freq = new TreeMap<>();\n        for (int i=0;i<n;i++) {\n            for (String w : sc.nextLine().toLowerCase().split("\\\\s+"))\n                freq.merge(w, 1, Integer::sum);\n        }\n        freq.forEach((k,v)->System.out.println(k+" "+v));\n    }\n}',
  E'[{"input":"2\\nhello world\\nhello java","output":"hello 2\\njava 1\\nworld 1","hidden":false}]',
  E'hello 2\njava 1\nworld 1')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── PYTHON – EASY ───────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (41, 'List Comprehension Sum',
  'Given N integers, use a list comprehension to compute the sum of squares of even numbers.',
  'EASY', 'PYTHON', 'PYTHON',
  'First line: N. Second line: N space-separated integers.',
  'Print the sum of squares of even numbers.',
  E'5\n1 2 3 4 5', '20', '1 <= N <= 1000',
  'n = int(input())\nnums = list(map(int, input().split()))\nprint(sum(x*x for x in nums if x % 2 == 0))',
  E'[{"input":"5\\n1 2 3 4 5","output":"20","hidden":false},{"input":"3\\n1 3 5","output":"0","hidden":true}]',
  '20')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (42, 'Dictionary Word Count',
  'Given a sentence, use a dictionary to count word frequencies and print them sorted alphabetically.',
  'EASY', 'PYTHON', 'PYTHON',
  'A single line containing a sentence.',
  'Each word and its count, sorted alphabetically.',
  'the cat sat on the mat',
  E'cat 1\nmat 1\non 1\nsat 1\nthe 2',
  '1 <= length <= 1000',
  E'line = input().split()\nfreq = {}\nfor w in line:\n    freq[w] = freq.get(w, 0) + 1\nfor k in sorted(freq):\n    print(k, freq[k])',
  E'[{"input":"the cat sat on the mat","output":"cat 1\\nmat 1\\non 1\\nsat 1\\nthe 2","hidden":false}]',
  E'cat 1\nmat 1\non 1\nsat 1\nthe 2')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── PYTHON – MEDIUM ─────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (43, 'Generator Fibonacci',
  'Write a Python generator that yields Fibonacci numbers. Print first N Fibonacci numbers.',
  'MEDIUM', 'PYTHON', 'PYTHON',
  'A single integer N.',
  'Print N Fibonacci numbers, one per line.',
  '6', E'0\n1\n1\n2\n3\n5', '1 <= N <= 50',
  E'def fib_gen():\n    a, b = 0, 1\n    while True:\n        yield a\n        a, b = b, a + b\n\nn = int(input())\ngen = fib_gen()\nfor _ in range(n):\n    print(next(gen))',
  E'[{"input":"6","output":"0\\n1\\n1\\n2\\n3\\n5","hidden":false},{"input":"1","output":"0","hidden":true}]',
  E'0\n1\n1\n2\n3\n5')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ── PYTHON – HARD ───────────────────────────────────────────
INSERT INTO problems (id, title, description, difficulty, topic, language,
  input_format, output_format, sample_input, sample_output, constraints,
  starter_code, test_cases_json, expected_output)
VALUES (44, 'Decorator Timer',
  'Write a decorator that measures execution time of a function. Apply it to a function that computes factorial of N and prints the result and time taken (in ms, rounded to 0 decimal places).',
  'HARD', 'PYTHON', 'PYTHON',
  'A single integer N.',
  'Print factorial of N on first line, time in ms on second line.',
  '5', E'120\n0',
  '1 <= N <= 15',
  E'import time\nimport functools\n\ndef timer(func):\n    @functools.wraps(func)\n    def wrapper(*args, **kwargs):\n        start = time.time()\n        result = func(*args, **kwargs)\n        elapsed = round((time.time() - start) * 1000)\n        return result, elapsed\n    return wrapper\n\n@timer\ndef factorial(n):\n    return 1 if n <= 1 else n * factorial(n-1)[0]\n\nn = int(input())\nresult, ms = factorial(n)\nprint(result)\nprint(ms)',
  E'[{"input":"5","output":"120\\n0","hidden":false},{"input":"10","output":"3628800\\n0","hidden":true}]',
  E'120\n0')
ON CONFLICT (id) DO UPDATE SET
  title=EXCLUDED.title, description=EXCLUDED.description,
  difficulty=EXCLUDED.difficulty, topic=EXCLUDED.topic, language=EXCLUDED.language,
  starter_code=EXCLUDED.starter_code, test_cases_json=EXCLUDED.test_cases_json,
  expected_output=EXCLUDED.expected_output, input_format=EXCLUDED.input_format,
  output_format=EXCLUDED.output_format, sample_input=EXCLUDED.sample_input,
  sample_output=EXCLUDED.sample_output, constraints=EXCLUDED.constraints;

-- ============================================================
--  TAGS – populate problem_tags join table
--  (DELETE + INSERT pattern so re-runs stay clean)
-- ============================================================
DELETE FROM problem_tags WHERE problem_id IN (1,2,3,4,11,12,13,14,15,21,22,23,24,31,32,33,34,41,42,43,44);

-- DSA tags
INSERT INTO problem_tags (problem_id, tags) VALUES
  (1,  'Arrays'),   (1,  'HashMap'),
  (2,  'Strings'),  (2,  'Arrays'),
  (3,  'Arrays'),   (3,  'Recursion'),
  (4,  'Arrays'),   (4,  'Dynamic Programming');

-- PROBLEM_SOLVING tags
INSERT INTO problem_tags (problem_id, tags) VALUES
  (11, 'Recursion'),         (11, 'Mathematical Thinking'),
  (12, 'Strings'),           (12, 'Logic Problems'),
  (13, 'Mathematical Thinking'), (13, 'Logic Problems'),
  (14, 'Strings'),           (14, 'Logic Problems'),
  (15, 'Dynamic Programming'),(15, 'Optimization');

-- SQL tags
INSERT INTO problem_tags (problem_id, tags) VALUES
  (21, 'Aggregations'),      (21, 'Subqueries'),
  (22, 'Aggregations'),      (22, 'Subqueries'),
  (23, 'Group By'),          (23, 'Aggregations'),
  (24, 'Ranking'),           (24, 'Window Functions');

-- JAVA tags
INSERT INTO problem_tags (problem_id, tags) VALUES
  (31, 'Collections'),       (31, 'Java 8+'),
  (32, 'Strings'),           (32, 'Java 8+'),
  (33, 'Collections'),       (33, 'OOP'),
  (34, 'Collections'),       (34, 'Streams');

-- PYTHON tags
INSERT INTO problem_tags (problem_id, tags) VALUES
  (41, 'Lists'),             (41, 'Pythonic Coding'),
  (42, 'Dictionaries'),      (42, 'Pythonic Coding'),
  (43, 'Generators'),        (43, 'OOP'),
  (44, 'Decorators'),        (44, 'OOP');

-- ============================================================
--  TEST CASES (replace for correctness)
-- ============================================================
DELETE FROM test_cases WHERE problem_id IN (1,2,3,4,11,12,13,14,15,21,22,23,24,31,32,33,34,41,42,43,44);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Two Sum
(1, E'4\n2 7 11 15\n9', '0 1', false),
(1, E'3\n3 2 4\n6', '1 2', true),
(1, E'2\n3 3\n6', '0 1', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Palindrome
(2, '121', 'true', false),
(2, '-121', 'false', true),
(2, '10', 'false', true),
(2, '0', 'true', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Reverse Array
(3, E'5\n1 2 3 4 5', '5 4 3 2 1', false),
(3, E'1\n42', '42', true),
(3, E'4\n10 20 30 40', '40 30 20 10', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Max Subarray
(4, E'9\n-2 1 -3 4 -1 2 1 -5 4', '6', false),
(4, E'1\n1', '1', true),
(4, E'3\n-3 -2 -1', '-1', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Fibonacci
(11, '6', '8', false),
(11, '0', '0', true),
(11, '1', '1', true),
(11, '10', '55', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Count Vowels
(12, 'Hello World', '3', false),
(12, 'aeiou', '5', true),
(12, 'rhythm', '0', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Prime Check
(13, '17', 'Prime', false),
(13, '1', 'Not Prime', true),
(13, '2', 'Prime', true),
(13, '100', 'Not Prime', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Anagram Check
(14, E'listen\nsilent', 'true', false),
(14, E'hello\nworld', 'false', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Sum of Array
(31, E'5\n1\n2\n3\n4\n5', '15', false),
(31, E'1\n42', '42', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Count Words
(32, 'The quick brown fox', '4', false),
(32, 'hello', '1', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- List Comprehension Sum
(41, E'5\n1 2 3 4 5', '20', false),
(41, E'3\n1 3 5', '0', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Dictionary Word Count
(42, 'the cat sat on the mat', E'cat 1\nmat 1\non 1\nsat 1\nthe 2', false);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Generator Fibonacci
(43, '6', E'0\n1\n1\n2\n3\n5', false),
(43, '1', '0', true);
