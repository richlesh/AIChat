// A sample that touches every CPUSim64 token type
/* block comment */
#include <system/io.asm>
#define BUFFER_SIZE 64

#def_func   sumTo(n)
    #var    total, i
    move    total, 0
    load    i, n
LOOP:
    add     total, i
    sub     i, 1
    jump    nz, LOOP
    #return total
#end_func

MAIN:
    #call   sumTo(10)
    store   r0, RESULT[r1]
    move    f1, 3.1415
    cmp     r0, 'a'
    #if_cond r0 == 55
        #call putline("sum is 55\n")
    #end_cond
    int     iEXIT
    stop
    stop
RESULT: .DCI    0x1000
TEXT:   .DCS    "Hello \u{263A}"
WORDS:  .DCW    1, 2, 0xff
