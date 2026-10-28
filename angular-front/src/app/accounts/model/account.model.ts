export interface AccountModel{
  id? : string,
  balance? : number
  createdAt? : string
  type?:string
  customerId?:number
}
export enum RequestStatus{
  SUCCESS, ERROR
}
export interface AccountListState{
  accounts?:AccountModel[],
  status? : RequestStatus,
  errorMessage?:string
}
