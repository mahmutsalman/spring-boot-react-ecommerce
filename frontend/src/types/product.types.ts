// Product entity
export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  imageUrl: string;
  stock: number;
  category: string;
}

// Product list response
export interface ProductListResponse {
  products: Product[];
  totalCount: number;
}
