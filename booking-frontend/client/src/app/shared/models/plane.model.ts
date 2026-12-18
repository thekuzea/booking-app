export interface Plane {
  id: string;
  name: string;
  numberOfRows: number;
  numberOfColumns: number;
}

export interface PlaneRequest {
  name: string;
  numberOfRows: number;
  numberOfColumns: number;
}
