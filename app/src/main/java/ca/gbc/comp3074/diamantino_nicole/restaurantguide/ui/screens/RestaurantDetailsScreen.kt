package ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens

import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.model.Restaurant
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.data.RestaurantDatabase
import kotlinx.coroutines.launch

@Composable
fun RestaurantDetailsScreen(
    restaurantName: String,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onMapClick: () -> Unit,
    restaurant: Restaurant? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val restaurantStorage = remember(context) {
        RestaurantDatabase.getDatabase(context)
            .restaurantDataStorage()
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var isDeleting by remember {
        mutableStateOf(false)
    }

    val name = restaurant?.name ?: restaurantName
    val address = restaurant?.address ?: "Address unavailable"
    val phone = restaurant?.phoneNo ?: "Phone unavailable"
    val description = restaurant?.description ?: "No description"
    val tags = restaurant?.tags ?: "No tags"
    val rating = restaurant?.rating ?: 0f
    val safeRating = rating.toInt().coerceIn(0, 5)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Back navigation
            TextButton(
                onClick = onBackClick,
                enabled = !isDeleting
            ) {
                Text("← Back to restaurants")
            }

            // Restaurant header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "RESTAURANT DETAILS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Text(
                        text = tags.ifBlank { "No cuisine specified" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "★".repeat(safeRating) +
                                    "☆".repeat(5 - safeRating),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )

                        Text(
                            text = "$safeRating/5",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            // Restaurant information
            Text(
                text = "Restaurant Information",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    RestaurantInfoItem(
                        label = "Address",
                        value = address
                    )

                    HorizontalDivider()

                    RestaurantInfoItem(
                        label = "Phone Number",
                        value = phone
                    )

                    HorizontalDivider()

                    RestaurantInfoItem(
                        label = "Description",
                        value = description
                    )

                    HorizontalDivider()

                    RestaurantInfoItem(
                        label = "Cuisine & Tags",
                        value = tags
                    )
                }
            }

            // Restaurant actions
            Text(
                text = "Restaurant Actions",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Edit restaurant
            Button(
                onClick = onEditClick,
                enabled = restaurant != null && !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Edit Restaurant")
            }

            // View Map
            OutlinedButton(
                onClick = {
                    try {
                        val mapUrl = Uri.parse(
                            "https://www.google.com/maps/search/?api=1&query=" +
                                    Uri.encode(address)
                        )

                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            mapUrl
                        )

                        context.startActivity(intent)

                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "No application available to open maps.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = restaurant != null &&
                        address.isNotBlank() &&
                        !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("View Map")
            }

            // Directions
            OutlinedButton(
                onClick = onMapClick,
                enabled = restaurant != null && !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Get Directions")
            }

            // Share restaurant details
            OutlinedButton(
                onClick = {
                    val shareMessage = """
                        Restaurant Name: $name
                        Address: $address
                        Phone: $phone
                        Description: $description
                        Tags: $tags
                        Rating: $rating/5 stars

                        Shared from Restaurant Guide App
                    """.trimIndent()

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"

                        putExtra(
                            Intent.EXTRA_SUBJECT,
                            "Restaurant Recommendation"
                        )

                        putExtra(
                            Intent.EXTRA_TEXT,
                            shareMessage
                        )
                    }

                    try {
                        val chooser = Intent.createChooser(
                            shareIntent,
                            "Share Restaurant"
                        )

                        context.startActivity(chooser)

                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "No sharing application available.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = restaurant != null && !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Share Restaurant")
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Delete restaurant
            Button(
                onClick = {
                    showDeleteDialog = true
                },
                enabled = restaurant != null && !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(
                    if (isDeleting) {
                        "Deleting..."
                    } else {
                        "Delete Restaurant"
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Delete confirmation
    if (showDeleteDialog && restaurant != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) {
                    showDeleteDialog = false
                }
            },

            title = {
                Text("Delete Restaurant")
            },

            text = {
                Text(
                    "Are you sure you want to delete " +
                            "${restaurant.name}? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        if (!isDeleting) {
                            isDeleting = true

                            coroutineScope.launch {
                                try {
                                    restaurantStorage
                                        .deleteRestaurant(restaurant)

                                    showDeleteDialog = false

                                    Toast.makeText(
                                        context,
                                        "Restaurant deleted successfully!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    onBackClick()

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Error deleting restaurant.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    isDeleting = false
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Reusable restaurant information component
@Composable
private fun RestaurantInfoItem(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = value.ifBlank { "Not provided" },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}