import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatBadgeModule } from '@angular/material/badge';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { AuthService } from '../../auth.service';

// === THÊM MODULES MỚI CHO TÌM KIẾM NÂNG CAO ===
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { FormControl } from '@angular/forms';
import { Observable } from 'rxjs';
import { map, startWith } from 'rxjs/operators';
// =================================================

@Component({
    selector: 'app-header',
    standalone: true,
    imports: [
        CommonModule,
        MatToolbarModule,
        MatButtonModule,
        MatIconModule,
        MatBadgeModule,
        MatMenuModule,
        MatDividerModule,
        // === THÊM MODULES VÀO IMPORTS ===
        FormsModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatAutocompleteModule
    ],
    templateUrl: './header.html',
    styleUrl: './header.css'
})
export class Header {
    @Input() cartItemCount: number = 0;
    currentUser: any = null;

    // === LOGIC MỚI CHO GỢI Ý TÌM KIẾM ===
    searchControl = new FormControl('');
    searchSuggestions: string[] = ['Nhẫn kim cương', 'Dây chuyền vàng', 'Bông tai bạc', 'Vòng tay charm', 'Lắc chân'];
    filteredSuggestions!: Observable<string[]>;
    // =====================================

    constructor(
        public router: Router,
        private authService: AuthService
    ) {
        this.authService.currentUser$.subscribe(user => {
            this.currentUser = user;
        });
    }

    ngOnInit() {
        // Khởi tạo logic lọc gợi ý
        this.filteredSuggestions = this.searchControl.valueChanges.pipe(
            startWith(''),
            map(value => this._filter(value || '')),
        );
    }

    private _filter(value: string): string[] {
        const filterValue = value.toLowerCase();
        return this.searchSuggestions.filter(option => option.toLowerCase().includes(filterValue));
    }

    performSearch() {
        const keyword = this.searchControl.value;
        if (keyword && keyword.trim()) {
            this.router.navigate(['/search'], { queryParams: { q: keyword.trim() } });
            this.searchControl.setValue(''); // Xóa nội dung ô tìm kiếm sau khi tìm
        }
    }

    // (Các hàm còn lại giữ nguyên)
    navigateToHome() { this.router.navigate(['/']); }
    navigateToLogin() { this.router.navigate(['/login']); }
    navigateToRegister() { this.router.navigate(['/register']); } // Thêm hàm đăng ký
    navigateToCart() { this.router.navigate(['/cart']); }
    logout() { this.authService.logout(); this.router.navigate(['/login']); }
    navigateToProfile() { this.router.navigate(['/profile']); }
    navigateToOrderHistory() { this.router.navigate(['/order-history']); }
    navigateToWishlist() { this.router.navigate(['/wishlist']); }
    navigateToAdmin() { this.router.navigate(['/admin']); }
    getInitials(): string {
        if (this.currentUser && this.currentUser.fullName) {
            return this.currentUser.fullName.split(' ').map((n: string) => n[0]).join('').toUpperCase().substring(0, 2);
        }
        return 'U';
    }
    isAdmin(): boolean {
        return this.authService.isAdmin(); // Dùng hàm có sẵn từ service cho gọn
    }
}