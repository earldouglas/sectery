package sectery.control

import scala.annotation.tailrec

trait Monad[F[_]]:
  def pure[A](value: => A): F[A]
  def flatMap[A, B](fa: F[A])(f: A => F[B]): F[B]
  def map[A, B](fa: F[A])(f: A => B): F[B] =
    flatMap(fa)(a => pure(f(a)))
  def ap[A, B](ff: F[A => B])(fa: F[A]): F[B] =
    flatMap(ff)(f => map(fa)(f))
  def map2[A, B, Z](fa: F[A], fb: F[B])(f: (A, B) => Z): F[Z] =
    flatMap(fa)(a => map(fb)(b => f(a, b)))
  @tailrec final def reduce[A](z: F[A], next: F[A]*)(
      f: (A, A) => A
  ): F[A] =
    if next.isEmpty then z
    else reduce(map2(z, next.head)(f), next.tail*)(f)

object Monad:
  extension [A, F[_]: Monad](fa: F[A])
    def flatMap[B](f: A => F[B]): F[B] =
      summon[Monad[F]].flatMap(fa)(f)
    def map[B](f: A => B): F[B] =
      summon[Monad[F]].map(fa)(f)
