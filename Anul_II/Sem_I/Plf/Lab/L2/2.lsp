(defun parcurg_st (arb nv nm)
  (cond
   ((null arb) nil)
   ((= nv(+ 1 nm)) nil)
   (t (cons (car arb) (cons (cadr arb) (parcurg_st (cddr arb) (+ 1 nv) (+ (cadr arb) nm)))))
  )
)

(defun stang (arb)
  (parcurg_st (cddr arb) 0 0)
)

(defun parcurg_dr (arb nv nm)
  (cond
   ((null arb) nil)
   ((= nv (+ 1 nm)) arb)
   (t (parcurg_dr (cddr arb) (+ 1 nv) (+ (cadr arb) nm)))
  )
)

(defun drept (arb)
  (parcurg_dr (cddr arb) 0 0)
)

(defun nivelK (arb k)
  (cond
   ((null arb) nil)
   ((= k 0) (list (car arb)))
   (t (append (nivelK(stang arb) (- k 1)) (nivelK(drept arb) (- k 1))))
  )
)

(defun numarare (arb k)
  (cond
   ((null arb) k)
   (t(+ (+ (numarare (drept arb) (+ k 1)))(+ ( numarare(stang arb) 0))))
  )
)

(defun nrDr (arb)
  (numarare (drept arb) 0))


;Teste
; (nivelK '(A 2 B 0 C 2 D 0 E 0) 0)                     (A)
; (nivelK '(A 2 B 0 C 2 D 0 E 0) 1)                     (B C)
; (nivelK '(A 2 B 0 C 2 D 0 E 0) 2)                     (D E)
; (nivelK '(A 2 B 0 C 2 D 0 E 0) 3)                     NIL
; (nivelK '(a 2 b 2 c 1 i 0 f 1 g 0 d 2 e 0 h 0) 2)     (C F E H)
; (nivelK '(a 2 b 2 c 1 i 0 f 1 g 0 d 2 e 0 h 0) 3)     (I G)
; (nivelK '(A 1 B 1 C 0) 2)                             (C)
; (nivelK '(A 0) 0)                                     (A)
; (nivelK '(A 2 B 1 D 2 E 0 F 1 G 2 H 0 I 0 C 2 J 0 K 1 L 1 M 1 N 2 Q 0 P 0) 3)       (E F L)