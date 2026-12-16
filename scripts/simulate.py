"""Reproduce the independent numerical check from the repository root."""
from pathlib import Path
import random
import csv
from decimal import Decimal
import matplotlib.pyplot as plt
from matplotlib.ticker import FuncFormatter

out = Path('docs')
rng = random.Random(42017)
wins = 0
x, y = [0], [0]
with (out / 'simulation.csv').open('w', newline='') as file:
    rows = csv.writer(file, lineterminator='\n')
    rows.writerow(['rounds', 'wins', 'win_rate', 'player_net', 'house_net', 'expected_player_net'])
    for n in range(1, 1_000_001):
        wins += rng.randrange(8) in (3, 5, 6, 7)
        if n % 1000 == 0:
            money = Decimal(wins * 1990 - n * 1000) / 100
            x.append(n)
            y.append(money)
            if n in (1000, 10000, 100000, 1000000):
                rows.writerow([n, wins, Decimal(wins)/n, money, -money, -n * Decimal('0.05')])

fig, ax = plt.subplots(figsize=(11, 5.5), layout='constrained')
ax.axhline(0, color='#334155', lw=1)
ax.plot(x, [-v for v in y], color='#117867', label='Casino', lw=1.6)
ax.plot(x, y, color='#af3e3b', label='Spieler', lw=1.6)
ax.plot(x, [-n / 20 for n in x], color='#172554', ls='--', label='Erwartungswert des Spielers')
ax.set_title('Eine Million Runden mit je 10 Einheiten Einsatz', loc='left', weight='bold', pad=14)
ax.set(xlabel='Runden', ylabel='Kumulierter Nettogewinn in Spielgeldeinheiten', xlim=(0, 1000000))
for axis in [ax.xaxis, ax.yaxis]:
    axis.set_major_formatter(FuncFormatter(lambda v, _: f'{v:,.0f}'.replace(',', '.')))
ax.spines[['top', 'right']].set_visible(False)
ax.grid(axis='y', alpha=.18)
ax.legend(frameon=False, loc='upper left')
fig.savefig(out / 'simulation.png', dpi=150)
