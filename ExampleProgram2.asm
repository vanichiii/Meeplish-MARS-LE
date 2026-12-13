# Meeplish bitwise flag demonstration

# 13 = 1101 in binary
# 10 = 1010 in binary
li $t1, 13
li $t2, 10

AND $t3,$t1,$t2
OR $t4,$t1,$t2
XOR $t5,$t1,$t2

# Combine the AND and XOR results
ADD $t6,$t3,$t5