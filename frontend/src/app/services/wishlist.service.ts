import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, ApiWishlistItem } from '../models/api-response.model';
import { WishlistItem } from '../models/wishlist-item.model';
import { map } from 'rxjs';


@Injectable({
  providedIn: 'root'
})
export class WishlistService {
  private apiUrl = '/api/wishlist'; // URL API gốc

  constructor(private http: HttpClient) { }

  /**
   * Lấy danh sách sản phẩm yêu thích của người dùng hiện tại
   */
  getWishlist(): Observable<WishlistItem[]> {
    return this.http
      .get<ApiResponse<ApiWishlistItem[]>>('/api/wishlist')
      .pipe(
        map(res => (res.data || []).map((i): WishlistItem => ({
          id: String(i.id),
          productId: String(i.productId),
          name: i.productName,                 // <- map name
          price: i.currentPrice,               // <- map price
          originalPrice: i.originalPrice,
          discount: i.discountPercentage,      // <- map discount
          image: i.productImage,               // <- map image
          category: '',                        // (chưa có từ BE)
          description: '',                     // (chưa có từ BE)
          inStock: i.isInStock,                // <- map stock flag
          stockQuantity: i.stock,              // <- map stock quantity
          addedDate: i.addedAt,                // <- map date
          size: undefined,
          color: undefined,
        })))
      );
  }

  /**
   * Thêm một sản phẩm vào danh sách yêu thích bằng productId
   */
  addToWishlist(productId: number | string): Observable<ApiResponse<WishlistItem>> {
    return this.http.post<ApiResponse<WishlistItem>>(`${this.apiUrl}/${productId}`, {});
  }

  /**
   * Xóa một sản phẩm khỏi danh sách yêu thích bằng productId
   */
  removeFromWishlist(productId: number | string): Observable<ApiResponse<string>> {
    return this.http.delete<ApiResponse<string>>(`${this.apiUrl}/${productId}`);
  }

  /**
   * === HÀM MỚI QUAN TRỌNG ===
   * Kiểm tra xem một sản phẩm có trong danh sách yêu thích không
   */
  isInWishlist(productId: number | string): Observable<ApiResponse<boolean>> {
    return this.http.get<ApiResponse<boolean>>(`${this.apiUrl}/${productId}/check`);
  }
}