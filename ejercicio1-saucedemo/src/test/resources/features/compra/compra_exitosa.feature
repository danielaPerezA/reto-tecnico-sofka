# language: es
@compra @e2e
Característica: Compra de productos en la tienda Swag Labs
  Como cliente de la tienda Swag Labs
  Quiero agregar productos a mi carrito y completar el proceso de pago
  Para adquirir los productos que necesito

  Antecedentes:
    Dado que el cliente inicia sesión en la tienda como usuario "estandar"

  @compra_exitosa
  Escenario: Compra exitosa de varios productos con datos de envío válidos
    Cuando agrega al carrito los siguientes productos
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    Y consulta su carrito de compras
    Entonces debería ver en el carrito los productos agregados
    Cuando realiza la compra con sus datos de envío
    Entonces debería ver el mensaje de confirmación "THANK YOU FOR YOUR ORDER"

