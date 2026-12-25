import { Component, computed, input } from '@angular/core';

export interface Part { nom: string; valeur: number; couleur: string; }

@Component({
  selector: 'app-donut',
  template: `
    <div class="boite">
      <h5>{{ titre() }}</h5>
      <div class="corps">
        <svg viewBox="0 0 42 42" role="img" [attr.aria-label]="titre()">
          <circle cx="21" cy="21" r="15.915" stroke="#e8edf5" />
          @for (a of arcs(); track a.nom) {
            <circle cx="21" cy="21" r="15.915" [attr.stroke]="a.couleur"
              [attr.stroke-dasharray]="a.pct + ' ' + (100 - a.pct)" [attr.stroke-dashoffset]="25 - a.debut" />
          }
          <text x="21" y="23">{{ total() }}</text>
        </svg>
        <ul>
          @for (a of arcs(); track a.nom) {
            <li><i [style.background]="a.couleur"></i>{{ a.nom }}<b>{{ a.pct.toFixed(1) }} %</b></li>
          }
        </ul>
      </div>
    </div>`,
  styles: `
    .boite{background:#fff;border-radius:16px;padding:1.2rem;margin:1rem 0;box-shadow:0 8px 24px rgba(10,42,94,.07)}
    .corps{display:flex;flex-wrap:wrap;gap:1.5rem;align-items:center}
    svg{width:180px} circle{fill:none;stroke-width:4;transition:stroke-dasharray .7s}
    text{font-size:6px;font-weight:800;text-anchor:middle;fill:#0A2A5E}
    ul{flex:1;min-width:200px;list-style:none;padding:0;margin:0}
    li{display:flex;align-items:center;gap:.6rem;padding:.5rem;border-radius:8px} li:hover{background:#f0f4ff}
    li b{margin-left:auto} i{width:12px;height:12px;border-radius:50%}`
})
export class DonutComponent {
  titre = input.required<string>();
  parts = input.required<Part[]>();
  total = computed(() => this.parts().reduce((s, p) => s + p.valeur, 0).toLocaleString('fr-FR'));
  arcs = computed(() => {
    const somme = this.parts().reduce((s, p) => s + p.valeur, 0);
    let debut = 0;
    return this.parts().map(p => {
      const pct = somme ? p.valeur * 100 / somme : 0;
      const arc = { ...p, pct, debut };
      debut += pct;
      return arc;
    });
  });
}
