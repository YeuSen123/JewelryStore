export interface WishlistItem {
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