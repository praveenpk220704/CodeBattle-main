-- PROGRAMMING category problems (IDs 11-14 range, use existing slots 11,12,13,14)
UPDATE problems SET
  title = 'Fibonacci Number',
  description = 'Given a number N, print the Nth Fibonacci number. The Fibonacci sequence is defined as: F(0) = 0, F(1) = 1, and F(n) = F(n-1) + F(n-2) for n > 1. The sequence starts: 0, 1, 1, 2, 3, 5, 8, 13, 21, 34...',
  difficulty = 'EASY',
  topic = 'PROGRAMMING',
  input_format = 'A single integer N (0-indexed).',
  output_format = 'Print the Nth Fibonacci number.',
  sample_input = '6',
  sample_output = '8',
  constraints = '0 <= N <= 30',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Compute the Nth Fibonacci number\n        // F(0)=0, F(1)=1, F(n)=F(n-1)+F(n-2)\n        System.out.println(/* your answer */);\n    }\n}',
  test_cases_json = '[]',
  expected_output = '8'
WHERE id = 11;

UPDATE problems SET
  title = 'Count Vowels',
  description = 'Given a string, count the number of vowels (a, e, i, o, u) in it. The check should be case-insensitive (both uppercase and lowercase vowels count). Print the total count.',
  difficulty = 'EASY',
  topic = 'PROGRAMMING',
  input_format = 'A single line containing a string (may include spaces and punctuation).',
  output_format = 'Print a single integer representing the count of vowels.',
  sample_input = 'Hello World',
  sample_output = '3',
  constraints = '1 <= length of string <= 1000',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String line = sc.nextLine();\n        // Count vowels (case insensitive)\n        System.out.println(/* your answer */);\n    }\n}',
  test_cases_json = '[]',
  expected_output = '3'
WHERE id = 12;

UPDATE problems SET
  title = 'Prime Number Check',
  description = 'Given an integer N, determine whether it is a prime number. A prime number is a natural number greater than 1 that has no positive divisors other than 1 and itself. Print "Prime" if it is prime, otherwise print "Not Prime".',
  difficulty = 'MEDIUM',
  topic = 'PROGRAMMING',
  input_format = 'A single integer N.',
  output_format = 'Print "Prime" or "Not Prime".',
  sample_input = '17',
  sample_output = 'Prime',
  constraints = '1 <= N <= 10^6',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Check if n is prime\n        // Print "Prime" or "Not Prime"\n    }\n}',
  test_cases_json = '[]',
  expected_output = 'Prime'
WHERE id = 13;

UPDATE problems SET
  title = 'Anagram Check',
  description = 'Given two strings, determine if they are anagrams of each other. Two strings are anagrams if they contain the same characters in the same frequency, regardless of order. Ignore spaces and treat the comparison as case-insensitive. Print "true" or "false".',
  difficulty = 'MEDIUM',
  topic = 'PROGRAMMING',
  input_format = 'Two lines, each containing one string.',
  output_format = 'Print "true" if the strings are anagrams, otherwise print "false".',
  sample_input = E'listen\nsilent',
  sample_output = 'true',
  constraints = '1 <= length of each string <= 10000',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s1 = sc.nextLine();\n        String s2 = sc.nextLine();\n        // Check if s1 and s2 are anagrams (case-insensitive)\n        // Print true or false\n    }\n}',
  test_cases_json = '[]',
  expected_output = 'true'
WHERE id = 14;

-- SQL category problems (IDs 21-24)
UPDATE problems SET
  title = 'Select All Employees',
  description = 'Write a SQL query to retrieve all employees from the employees table. The table has the following schema:\n\nemployees(id INT, name VARCHAR, department VARCHAR, salary INT)\n\nReturn all columns for all rows, ordered by id ascending.',
  difficulty = 'EASY',
  topic = 'SQL',
  input_format = 'The schema is pre-created. Write only the SELECT query.',
  output_format = 'All columns of the employees table ordered by id.',
  sample_input = E'CREATE TABLE employees (id INT, name VARCHAR(50), department VARCHAR(50), salary INT);\nINSERT INTO employees VALUES (1, ''Alice'', ''Engineering'', 90000);\nINSERT INTO employees VALUES (2, ''Bob'', ''Marketing'', 70000);\nINSERT INTO employees VALUES (3, ''Charlie'', ''Engineering'', 85000);\nSELECT * FROM employees ORDER BY id;',
  sample_output = E'1,Alice,Engineering,90000\n2,Bob,Marketing,70000\n3,Charlie,Engineering,85000',
  constraints = 'The table always has at least 1 row.',
  starter_code = E'-- Write your SQL query below\nSELECT * FROM employees ORDER BY id;',
  test_cases_json = '[]',
  expected_output = E'1,Alice,Engineering,90000\n2,Bob,Marketing,70000\n3,Charlie,Engineering,85000'
WHERE id = 21;

UPDATE problems SET
  title = 'High Salary Employees',
  description = 'Write a SQL query to find all employees with a salary greater than 80000. Use the employees table:\n\nemployees(id INT, name VARCHAR, department VARCHAR, salary INT)\n\nReturn only the name and salary columns, ordered by salary descending.',
  difficulty = 'EASY',
  topic = 'SQL',
  input_format = 'Pre-created employees table. Write only the SELECT query.',
  output_format = 'name and salary columns for employees earning > 80000, ordered by salary DESC.',
  sample_input = E'CREATE TABLE employees (id INT, name VARCHAR(50), department VARCHAR(50), salary INT);\nINSERT INTO employees VALUES (1, ''Alice'', ''Engineering'', 90000);\nINSERT INTO employees VALUES (2, ''Bob'', ''Marketing'', 70000);\nINSERT INTO employees VALUES (3, ''Charlie'', ''Engineering'', 85000);\nSELECT name, salary FROM employees WHERE salary > 80000 ORDER BY salary DESC;',
  sample_output = E'Alice,90000\nCharlie,85000',
  constraints = 'Salary values are positive integers.',
  starter_code = E'-- Write your SQL query below\nSELECT name, salary FROM employees WHERE salary > 80000 ORDER BY salary DESC;',
  test_cases_json = '[]',
  expected_output = E'Alice,90000\nCharlie,85000'
WHERE id = 22;

-- FRONTEND category problems (IDs 31-34)
UPDATE problems SET
  title = 'Sum of Array Elements',
  description = 'Given an array of N integers, calculate and print their sum. Read each element one per line.',
  difficulty = 'EASY',
  topic = 'FRONTEND',
  input_format = 'First line: integer N. Next N lines: one integer per line.',
  output_format = 'Print the sum of all elements.',
  sample_input = E'5\n1\n2\n3\n4\n5',
  sample_output = '15',
  constraints = '1 <= N <= 1000 | -10^6 <= arr[i] <= 10^6',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        long sum = 0;\n        for (int i = 0; i < n; i++) {\n            sum += sc.nextInt();\n        }\n        // Print the sum\n    }\n}',
  test_cases_json = '[]',
  expected_output = '15'
WHERE id = 31;

UPDATE problems SET
  title = 'Count Words in a String',
  description = 'Given a sentence, count the number of words in it. Words are separated by one or more spaces. Leading and trailing spaces should be ignored.',
  difficulty = 'EASY',
  topic = 'FRONTEND',
  input_format = 'A single line containing a sentence.',
  output_format = 'Print the number of words.',
  sample_input = 'The quick brown fox',
  sample_output = '4',
  constraints = '1 <= length <= 1000',
  starter_code = E'import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String line = sc.nextLine().trim();\n        // Count words separated by spaces\n        System.out.println(/* your answer */);\n    }\n}',
  test_cases_json = '[]',
  expected_output = '4'
WHERE id = 32;

-- Update test_cases for PROGRAMMING problems
DELETE FROM test_cases WHERE problem_id IN (11,12,13,14,21,22,31,32);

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
(12, 'rhythm', '0', true),
(12, 'Programming is Fun', '5', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Prime Check
(13, '17', 'Prime', false),
(13, '1', 'Not Prime', true),
(13, '2', 'Prime', true),
(13, '100', 'Not Prime', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Anagram Check
(14, E'listen\nsilent', 'true', false),
(14, E'hello\nworld', 'false', true),
(14, E'Astronomer\nMoon starer', 'true', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Sum of Array
(31, E'5\n1\n2\n3\n4\n5', '15', false),
(31, E'1\n42', '42', true),
(31, E'3\n-1\n0\n1', '0', true);

INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
-- Count Words
(32, 'The quick brown fox', '4', false),
(32, 'hello', '1', true),
(32, '  spaces   everywhere  ', '2', true);
