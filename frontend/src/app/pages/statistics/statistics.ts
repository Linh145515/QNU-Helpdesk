import {
  Component,
  inject,
  OnInit,
  signal
} from '@angular/core';

import { finalize } from 'rxjs';

import {
  Statistics as StatisticsData
} from '../../models/statistics.model';

import {
  StatisticsService
} from '../../services/statistics';

@Component({
  selector: 'app-statistics',
  imports: [],
  templateUrl: './statistics.html',
  styleUrl: './statistics.scss'
})
export class Statistics implements OnInit {
  private readonly statisticsService = inject(StatisticsService);

  statistics = signal<StatisticsData | null>(null);
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    this.loadStatistics();
  }

  loadStatistics(): void {
    this.loading.set(true);
    this.error.set('');

    this.statisticsService.getStatistics()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.statistics.set(data);
        },
        error: () => {
          this.error.set('Không thể tải dữ liệu thống kê.');
        }
      });
  }

  percentage(value: number, total: number): number {
    if (total === 0) {
      return 0;
    }

    return Math.round((value / total) * 100);
  }
}