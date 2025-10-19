import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatDividerModule } from '@angular/material/divider';
import { MatBadgeModule } from '@angular/material/badge';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { AuthService } from '../auth.service';
import { Header } from '../shared/header/header';
import { Footer } from '../shared/footer/footer';
import { BreadcrumbComponent, BreadcrumbItem } from '../shared/breadcrumb/breadcrumb';
import { WishlistService } from '../services/wishlist.service'; // <-- Thêm import

interface WishlistItem {
    id: string;
    productId: string;
    name: string;
    price: number;
    originalPrice?: number;
    discount?: number;
    image: string;
    category: string;
    description: string;
    inStock: boolean;
    stockQuantity: number;
    addedDate: string;
    size?: string;
    color?: string;
}

@Component({
    selector: 'app-wishlist',
    imports: [
        CommonModule,
        FormsModule,
        MatButtonModule,
        MatIconModule,
        MatCardModule,
        MatChipsModule,
        MatDividerModule,
        MatBadgeModule,
        MatCheckboxModule,
        Header,
        Footer,
        BreadcrumbComponent
    ],
    templateUrl: './wishlist.html',
    styleUrl: './wishlist.css'
})
export class Wishlist implements OnInit {
    currentUser: any = null;
    wishlistItems: WishlistItem[] = [];
    selectedItems: string[] = [];
    allSelected: boolean = false;

    // Breadcrumb items
    breadcrumbItems: BreadcrumbItem[] = [
        { label: 'Trang chủ', url: '/home' },
        { label: 'Danh sách yêu thích', active: true }
    ];

    constructor(
        public router: Router,
        private authService: AuthService,
        private wishlistService: WishlistService // <-- Inject service vào đây
    ) { }

    ngOnInit() {
        this.authService.currentUser$.subscribe(user => {
            this.currentUser = user;
            if (user) {
                this.loadWishlist(); // Chỉ tải wishlist khi đã đăng nhập
            }
        });
    }

    loadWishlist() {
  this.wishlistService.getWishlist().subscribe({
    next: (items: WishlistItem[]) => {
      this.wishlistItems = items;   // service trả sẵn ViewModel
    },
    error: (err: unknown) => {
      console.error('Lỗi khi tải wishlist:', err);
      this.wishlistItems = [];
    }
  });
}


    // Trong file wishlist.ts

removeFromWishlist(productId: string) { // <-- Thay itemId thành productId
    this.wishlistService.removeFromWishlist(productId).subscribe({
        next: (response) => {
            if (response.success) {
                // Xóa thành công trên server, bây giờ cập nhật giao diện
                this.wishlistItems = this.wishlistItems.filter(item => item.productId !== productId);
                this.selectedItems = this.selectedItems.filter(id => {
                    const item = this.wishlistItems.find(w => w.id === id);
                    return item ? item.productId !== productId : false;
                });
                this.updateAllSelected();
                console.log('Đã xóa thành công sản phẩm khỏi wishlist!');
            }
        },
        error: (err) => {
            console.error('Lỗi khi xóa sản phẩm khỏi wishlist:', err);
            alert('Đã có lỗi xảy ra, vui lòng thử lại.');
        }
    });
}

    toggleSelectAll() {
        this.allSelected = !this.allSelected;
        if (this.allSelected) {
            this.selectedItems = this.wishlistItems.map(item => item.id);
        } else {
            this.selectedItems = [];
        }
    }

    toggleItemSelection(itemId: string) {
        const index = this.selectedItems.indexOf(itemId);
        if (index > -1) {
            this.selectedItems.splice(index, 1);
        } else {
            this.selectedItems.push(itemId);
        }
        this.updateAllSelected();
    }

    updateAllSelected() {
        this.allSelected = this.selectedItems.length === this.wishlistItems.length;
    }


    removeSelectedItems() {
        this.wishlistItems = this.wishlistItems.filter(item => !this.selectedItems.includes(item.id));
        this.selectedItems = [];
        this.allSelected = false;
    }

    addToCart(item: WishlistItem) {
        if (!item.inStock) {
            alert('Sản phẩm hiện tại đã hết hàng!');
            return;
        }
        console.log('Adding to cart:', item);
        // Logic thêm vào giỏ hàng
    }

    addSelectedToCart() {
        const selectedItems = this.wishlistItems.filter(item =>
            this.selectedItems.includes(item.id) && item.inStock
        );

        if (selectedItems.length === 0) {
            alert('Không có sản phẩm nào có thể thêm vào giỏ hàng!');
            return;
        }

        console.log('Adding selected items to cart:', selectedItems);
        // Logic thêm tất cả vào giỏ hàng
    }

    navigateToProduct(productId: string) {
        this.router.navigate(['/product', productId]);
    }

    goBack() {
        this.router.navigate(['/']);
    }

    getWishlistCount(): number {
        return this.wishlistItems.length;
    }

    getSelectedCount(): number {
        return this.selectedItems.length;
    }

    getInStockCount(): number {
        return this.wishlistItems.filter(item => item.inStock).length;
    }

    getTotalValue(): number {
        return this.wishlistItems.reduce((total, item) => total + item.price, 0);
    }

    getTotalSavings(): number {
        return this.wishlistItems.reduce((total, item) => {
            if (item.originalPrice) {
                return total + (item.originalPrice - item.price);
            }
            return total;
        }, 0);
    }
}
