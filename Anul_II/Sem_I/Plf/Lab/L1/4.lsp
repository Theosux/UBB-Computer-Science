; L1 - problema 4

; a) suma a doi vectori
; a, b - vectorii (liste liniare de numere)
; daca unul e mai scurt, raman elementele celuilalt

(defun sumaV (a b)
    (cond
        ((null a) b)
        ((null b) a)
        (t (cons (+ (car a) (car b)) (sumaV (cdr a) (cdr b))))
    )
)

; b) lista atomilor de pe orice nivel, in aceeasi ordine
; l - lista neliniara

(defun atomi (l)
    (cond
        ((null l) nil)
        ((atom (car l)) (cons (car l) (atomi (cdr l))))
        (t (append (atomi (car l)) (atomi (cdr l))))
    )
)

; c) inverseaza doar secventele continue de atomi
; l - lista neliniara
; col - colectoare, secventa de atomi de pana acum, inversata

(defun invSecv (l col)
    (cond
        ((null l) col)
        ((atom (car l)) (invSecv (cdr l) (cons (car l) col)))
        (t (append col (cons (invSecv (car l) nil) (invSecv (cdr l) nil))))
    )
)

; functia principala, porneste cu colectoarea vida

(defun inversare (l)
    (invSecv l nil)
)

; d) maximul atomilor numerici de la nivelul superficial
; l - lista neliniara

(defun maxim (l)
    (cond
        ((null l) most-negative-double-float)
        ((numberp (car l)) (max (car l) (maxim (cdr l))))
        (t (maxim (cdr l)))
    )
)

; Teste:
; (sumaV '(1 2 3) '(4 5 6))                 (5 7 9)
; (sumaV '(1 2 3) '(10))                    (11 2 3)
; (sumaV '(10) '(1 2 3))                    (11 2 3)
; (sumaV '() '(1 2))                        (1 2)
; (sumaV '() '())                           NIL

; (atomi '(((A B) C) (D E)))                (A B C D E)
; (atomi '(1 (2 (3)) 4))                    (1 2 3 4)
; (atomi '(a b c))                          (A B C)
; (atomi '())                               NIL

; (inversare '(a b c (d (e f) g h i)))      (C B A (D (F E) I H G))
; (inversare '(1 2 3))                      (3 2 1)
; (inversare '((a b) c d))                  ((B A) D C)
; (inversare '(a b (c) d e))                (B A (C) E D)
; (inversare '())                           NIL

; (maxim '(1 a (20 30) 7 b 3))              7
; (maxim '(-5 -2 x))                        -2
; (maxim '(4))                              4
