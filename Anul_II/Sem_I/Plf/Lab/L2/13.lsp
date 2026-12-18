(defun apare (arb x)
  (cond
   ((null arb) nil)
   ((equal (car arb) x) t)
   (t (or (apare (cadr arb) x) (apare (caddr arb) x)))
  )
)

(defun cale (arb x)
  (cond
   ((null arb) nil)
   ((equal (car arb) x) (list (car arb)))
   ((apare (cadr arb) x) (cons (car arb) (cale (cadr arb) x)))
   ((apare (caddr arb) x) (cons (car arb) (cale (caddr arb) x)))
   (t nil)
  )
)

; Teste:
; (cale '(A (B) (C (D) (E))) 'E)               (A C E)
; (cale '(A (B) (C (D) (E))) 'B)               (A B)
; (cale '(A (B) (C (D) (E))) 'A)               (A)
; (cale '(A (B) (C (D) (E))) 'X)               NIL
; (cale '(a (b () (f)) (d (e))) 'f)            (A B F)
; (cale '(a (b () (f)) (d (e))) 'e)            (A D E)
; (cale '(1 (2 (4) (5)) (3 () (6 (7)))) 7)     (1 3 6 7)

; (apare '(A (B) (C (D) (E))) 'D)              T
; (apare '(A (B) (C (D) (E))) 'X)              NIL
; (cale '(A (B (D (E) (F (G (H) (I)))))(C (J) (K (L (M (N (Q))))))) 'M)    A C K L M