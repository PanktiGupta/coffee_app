package com.neatroots.coffee_app.data.local.db

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CoffeeCategory
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.CoffeeSize
import com.neatroots.coffee_app.domain.model.MilkOption
import com.neatroots.coffee_app.domain.model.SugarLevel

fun CoffeeProductEntity.toDomain(): CoffeeProduct = CoffeeProduct(
    id = id,
    name = name,
    shortDescription = shortDescription,
    fullDescription = fullDescription,
    basePriceInr = basePriceInr,
    category = runCatching { CoffeeCategory.valueOf(categoryName) }.getOrDefault(CoffeeCategory.ESPRESSO),
    imageRes = imageRes,
    ingredients = ingredientsCsv.split("|").filter { it.isNotBlank() },
    isPopular = isPopular,
    isBestSeller = isBestSeller,
    isNewArrival = isNewArrival,
    isRecommended = isRecommended,
    isHotAvailable = isHotAvailable,
    isIcedAvailable = isIcedAvailable,
    rating = rating,
)

fun CoffeeProduct.toEntity(): CoffeeProductEntity = CoffeeProductEntity(
    id = id,
    name = name,
    shortDescription = shortDescription,
    fullDescription = fullDescription,
    basePriceInr = basePriceInr,
    categoryName = category.name,
    imageRes = imageRes,
    ingredientsCsv = ingredients.joinToString("|"),
    isPopular = isPopular,
    isBestSeller = isBestSeller,
    isNewArrival = isNewArrival,
    isRecommended = isRecommended,
    isHotAvailable = isHotAvailable,
    isIcedAvailable = isIcedAvailable,
    rating = rating,
)

fun CartItemEntity.toDomain(): CartItem = CartItem(
    id = id,
    productId = productId,
    productName = productName,
    productImageRes = productImageRes,
    customization = CoffeeCustomization(
        size = runCatching { CoffeeSize.valueOf(sizeName) }.getOrDefault(CoffeeSize.MEDIUM),
        milk = runCatching { MilkOption.valueOf(milkName) }.getOrDefault(MilkOption.REGULAR),
        sugarLevel = runCatching { SugarLevel.valueOf(sugarLevelName) }.getOrDefault(SugarLevel.MEDIUM),
        extraEspressoShot = extraEspressoShot,
        extraWhippedCream = extraWhippedCream,
        quantity = quantity,
    ),
    unitPriceInr = unitPriceInr,
)
