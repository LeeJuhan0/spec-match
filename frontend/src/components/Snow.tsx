const FLAKES = Array.from({ length: 36 }, (_, index) => ({
  left: (index * 37) % 100,
  size: 4 + (index % 4) * 2,
  duration: 9 + (index % 7) * 2,
  delay: -((index * 13) % 17),
}))

export function Snow() {
  return (
    <div className="snow" aria-hidden>
      {FLAKES.map((flake, index) => (
        <span
          key={index}
          style={{ left: `${flake.left}%`, width: flake.size, height: flake.size, animationDuration: `${flake.duration}s`, animationDelay: `${flake.delay}s` }}
        />
      ))}
    </div>
  )
}
