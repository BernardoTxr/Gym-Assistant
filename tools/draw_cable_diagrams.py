"""Draw simple, monochrome exercise diagrams for a single cable column."""

from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / "app/src/main/assets/exercises"


def diagram(pulley_y, elbow, hand):
    ex, ey = elbow
    hx, hy = hand
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">
  <g fill="none" stroke-linecap="round" stroke-linejoin="round">
    <!-- A single adjustable cable column, with the pulley at the chosen height. -->
    <g stroke="#999" stroke-width="6">
      <rect x="48" y="42" width="55" height="396" rx="8"/>
      <path d="M59 60v300 M91 60v300 M44 440h65 M59 377h33 M59 390h33 M59 403h33 M59 416h33"/>
      <circle cx="76" cy="{pulley_y}" r="14" fill="#202020"/>
      <path d="M90 {pulley_y} L{hx} {hy}" stroke-width="4"/>
    </g>
    <!-- The torso and free arm stay fixed between the two frames. -->
    <g stroke="#f5f5f5" stroke-width="7">
      <circle cx="315" cy="94" r="29"/>
      <path d="M299 122v14 M331 122v14 M299 136 Q280 142 267 154
               M331 136 Q351 142 363 155
               M272 162 Q278 207 286 244 Q290 261 287 283
               M358 162 Q352 207 344 244 Q340 261 343 283
               M287 283 Q315 293 343 283
               M287 283 Q279 333 277 372 L267 444 Q266 458 279 458 L293 458
               Q302 456 304 443 L315 357 L326 443 Q328 456 337 458 L351 458
               Q364 458 363 444 L353 372 Q351 333 343 283
               M363 155 Q378 169 381 196 L387 248 Q388 257 381 260
               Q373 262 370 252 L358 197"/>
      <path d="M267 154 L{ex} {ey} L{hx} {hy}" stroke-width="12"/>
      <circle cx="{hx}" cy="{hy}" r="8" fill="#202020" stroke-width="5"/>
    </g>
  </g>
</svg>\n'''


def overhead_extension(hand):
    hx, hy = hand
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">
  <g fill="none" stroke-linecap="round" stroke-linejoin="round">
    <g stroke="#999" stroke-width="6">
      <rect x="48" y="42" width="55" height="396" rx="8"/>
      <path d="M59 60v300 M91 60v300 M44 440h65 M59 377h33 M59 390h33 M59 403h33 M59 416h33"/>
      <circle cx="76" cy="85" r="14" fill="#202020"/>
      <path d="M90 85 L{hx} {hy}" stroke-width="4"/>
    </g>
    <g stroke="#f5f5f5" stroke-width="7">
      <circle cx="330" cy="129" r="29"/>
      <path d="M318 154 L309 168 Q293 173 282 191 L251 270
               Q245 287 257 298 L281 306 Q294 310 300 296 L329 216 Q340 192 329 171 L330 158
               M257 298 Q243 320 238 348 L219 424 Q216 440 200 448 L184 454
               Q176 458 181 464 L209 464 Q223 462 232 453 L264 380
               M281 306 Q289 325 297 354 L313 436 Q316 449 329 452 L347 455
               Q354 459 350 465 L325 466 Q307 465 302 454 L272 382"/>
      <path d="M310 173 L365 154 L{hx} {hy}" stroke-width="12"/>
      <circle cx="{hx}" cy="{hy}" r="8" fill="#202020" stroke-width="5"/>
    </g>
  </g>
</svg>\n'''


def main():
    ASSETS.mkdir(parents=True, exist_ok=True)
    poses = {
        # The pulley position denotes high, shoulder-height or low.
        "cable-crossover-high": (80, ((220, 159), (166, 152)), ((250, 195), (321, 249))),
        "cable-crossover-middle": (185, ((220, 170), (167, 174)), ((248, 188), (322, 190))),
        "cable-crossover-low": (341, ((225, 210), (178, 252)), ((250, 167), (321, 147))),
        "single-arm-high-cable-curl": (85, ((223, 157), (165, 157)), ((223, 157), (272, 111))),
    }
    for slug, (pulley, start, finish) in poses.items():
        for frame, (elbow, hand) in ((1, start), (3, finish)):
            (ASSETS / f"{slug}-{frame}.svg").write_text(diagram(pulley, elbow, hand), encoding="utf-8")
    for frame, hand in ((1, (319, 119)), (3, (421, 139))):
        (ASSETS / f"overhead-cable-triceps-extension-{frame}.svg").write_text(overhead_extension(hand), encoding="utf-8")


if __name__ == "__main__":
    main()
