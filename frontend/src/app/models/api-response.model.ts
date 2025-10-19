export interface ApiWishlistItem {
  id: number;
  productId: number;
  productName: string;
  productSlug: string;
  productImage: string;
  currentPrice: number;
  originalPrice: number;
  salePrice: number;
  isOnSale: boolean;
  discountPercentage: number;
  isInStock: boolean;
  stock: number;
  addedAt: string;
  hasPriceDrop: boolean;
  priceDropAmount: number;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}