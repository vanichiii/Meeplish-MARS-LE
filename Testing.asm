# Valid Meeplish tests

li $t1, 7
li $t2, 5

ADD $t0,$t1,$t2      # Expected: 12
SUB $t3,$t1,$t2      # Expected: 2
AND $t4,$t1,$t2      # Expected: 5
OR $t5,$t1,$t2       # Expected: 7
XOR $t6,$t1,$t2      # Expected: 2