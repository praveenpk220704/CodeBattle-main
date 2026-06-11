-- Clear old test cases for problems 1-4 and insert real ones

DELETE FROM test_cases WHERE problem_id IN (1, 2, 3, 4);

-- Problem 1: Two Sum
INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
(1, E'4\n2 7 11 15\n9',   '0 1', false),
(1, E'3\n3 2 4\n6',        '1 2', true),
(1, E'2\n3 3\n6',          '0 1', true);

-- Problem 2: Palindrome Number
INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
(2, '121',   'true',  false),
(2, '-121',  'false', true),
(2, '10',    'false', true),
(2, '0',     'true',  true);

-- Problem 3: Reverse Array
INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
(3, E'5\n1 2 3 4 5',    '5 4 3 2 1',  false),
(3, E'1\n42',            '42',          true),
(3, E'4\n10 20 30 40',  '40 30 20 10', true);

-- Problem 4: Maximum Subarray Sum
INSERT INTO test_cases (problem_id, input, expected_output, is_hidden) VALUES
(4, E'9\n-2 1 -3 4 -1 2 1 -5 4', '6',   false),
(4, E'1\n1',                       '1',   true),
(4, E'5\n5 4 -1 7 8',              '23',  true),
(4, E'3\n-3 -2 -1',                '-1',  true);
